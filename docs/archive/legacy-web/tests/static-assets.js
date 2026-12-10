'use strict';

const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');

const LEGACY_ROOT = path.resolve(__dirname, '..');
const readLegacy = (relative) => fs.readFileSync(path.join(LEGACY_ROOT, relative), 'utf8');
const htmlPath = path.join(LEGACY_ROOT, 'android-assets', 'index.html');
const html = fs.readFileSync(htmlPath, 'utf8');

assert.match(html, /^\s*<!doctype html>/i, 'index.html must declare an HTML doctype');

for (const tag of ['html', 'head', 'body']) {
  const opens = (html.match(new RegExp('<' + tag + '(?:\\s|>)', 'gi')) || []).length;
  const closes = (html.match(new RegExp('</' + tag + '\\s*>', 'gi')) || []).length;
  assert.equal(opens, 1, 'index.html must contain exactly one <' + tag + '> element');
  assert.equal(closes, 1, 'index.html must contain exactly one </' + tag + '> element');
}

// Remove raw-text elements before scanning markup; their contents can contain
// HTML-looking strings that are JavaScript/CSS rather than document elements.
const markup = html
  .replace(/<!--[\s\S]*?-->/g, '')
  .replace(/<script\b[^>]*>[\s\S]*?<\/script\s*>/gi, '')
  .replace(/<style\b[^>]*>[\s\S]*?<\/style\s*>/gi, '');

const voidTags = new Set([
  'area', 'base', 'br', 'col', 'embed', 'hr', 'img', 'input', 'link',
  'meta', 'param', 'source', 'track', 'wbr'
]);
const optionalStartClosures = {
  li: ['li'],
  p: ['p'],
  option: ['option'],
  tr: ['tr'],
  td: ['td', 'th'],
  th: ['td', 'th'],
  dt: ['dt', 'dd'],
  dd: ['dt', 'dd'],
  tbody: ['tbody', 'tfoot'],
  thead: ['tbody', 'tfoot'],
  tfoot: ['tbody']
};
const stack = [];
const tokens = markup.match(/<!--[\s\S]*?-->|<![^>]*>|<\/?[a-z][^>]*>/gi) || [];

for (const token of tokens) {
  if (/^<!/.test(token)) continue;
  const closing = /^<\//.test(token);
  const match = token.match(/^<\/?([a-z][a-z0-9:-]*)/i);
  if (!match) continue;
  const tag = match[1].toLowerCase();

  if (closing) {
    const index = stack.lastIndexOf(tag);
    assert.notEqual(index, -1, 'unexpected closing tag: ' + token);
    stack.length = index;
    continue;
  }

  const optional = optionalStartClosures[tag] || [];
  if (optional.includes(stack[stack.length - 1])) stack.pop();
  if (!voidTags.has(tag) && !/\/>$/.test(token)) stack.push(tag);
}

assert.deepEqual(stack, [], 'unclosed HTML elements: ' + stack.join(', '));

// Catch duplicate static IDs, which make DOM lookups and accessibility labels
// ambiguous. IDs embedded in scripts/styles are intentionally excluded.
const ids = new Map();
for (const match of markup.matchAll(/\bid\s*=\s*(['"])(.*?)\1/gi)) {
  const id = match[2].trim();
  if (!id) continue;
  ids.set(id, (ids.get(id) || 0) + 1);
}
const duplicateIds = [...ids].filter(([, count]) => count > 1).map(([id]) => id);
assert.deepEqual(duplicateIds, [], 'duplicate HTML IDs: ' + duplicateIds.join(', '));

// Validate CSS block balance while ignoring braces inside comments and strings.
const styles = [...html.matchAll(/<style\b[^>]*>([\s\S]*?)<\/style\s*>/gi)];
assert.ok(styles.length > 0, 'expected at least one embedded stylesheet');
for (let block = 0; block < styles.length; block++) {
  const css = styles[block][1];
  let depth = 0;
  let quote = null;
  let comment = false;
  for (let i = 0; i < css.length; i++) {
    const ch = css[i];
    const next = css[i + 1];
    if (comment) {
      if (ch === '*' && next === '/') { comment = false; i++; }
      continue;
    }
    if (quote) {
      if (ch === '\\') { i++; continue; }
      if (ch === quote) quote = null;
      continue;
    }
    if (ch === '/' && next === '*') { comment = true; i++; continue; }
    if (ch === '"' || ch === "'") { quote = ch; continue; }
    if (ch === '{') depth++;
    if (ch === '}') {
      depth--;
      assert.ok(depth >= 0, 'extra closing CSS brace in style block ' + (block + 1));
    }
  }
  assert.equal(depth, 0, 'unclosed CSS block in style block ' + (block + 1));
  assert.equal(comment, false, 'unclosed CSS comment in style block ' + (block + 1));
  assert.equal(quote, null, 'unclosed CSS string in style block ' + (block + 1));
}

console.log('Static HTML/CSS checks passed.');


// Workout persistence must be loaded before the UI and kept identical in the
// canonical Web source, Android mirror and offline PWA cache.
const webHtml = readLegacy('web/index.html');
const webStore = readLegacy('web/workout-store.js');
const androidStore = readLegacy('android-assets/workout-store.js');
const webUi = readLegacy('web/workout-ui.js');
const androidUi = readLegacy('android-assets/workout-ui.js');
const webSw = readLegacy('web/sw.js');
const androidSw = readLegacy('android-assets/sw.js');
const syncScript = readLegacy('scripts/sync_web_to_android.py');
assert.ok(webHtml.indexOf('src="workout-store.js"') < webHtml.indexOf('src="workout-ui.js"'), 'workout store must load before workout UI');
assert.match(webHtml, /store:window\.WorkoutStore,storage:window\.localStorage/, 'workout UI must receive the validated repository and localStorage');
assert.match(webUi, /Store=deps\.store\|\|root\.WorkoutStore/, 'workout UI must resolve the injected WorkoutStore');
assert.match(webUi, /repository\.load\(\)/, 'workout UI must load through the repository');
assert.match(webUi, /repository\.save\(next\)/, 'workout UI must persist through the repository');
assert.doesNotMatch(webUi, /sto\(['"](?:exercises|workoutPlans|workoutSessions)['"]/, 'workout UI must not independently read/write workout keys');
assert.equal(webHtml, html, 'index.html web and Android copies must match');
assert.equal(webStore, androidStore, 'workout-store.js web and Android copies must match');
assert.equal(webUi, androidUi, 'workout-ui.js web and Android copies must match');
assert.equal(webSw, androidSw, 'service worker web and Android copies must match');
assert.match(webSw, /workout-store\.js/, 'PWA offline cache must include workout-store.js');
assert.match(syncScript, /"workout-store\.js"/, 'canonical-to-Android sync list must include workout-store.js');


// Backup/Restore must be shared between Web and Android and never depend on
// window.confirm, which is not implemented by the Android WebChromeClient.
const webBackup = readLegacy('web/backup.js');
const androidBackup = readLegacy('android-assets/backup.js');
assert.ok(webHtml.indexOf('src="workout-store.js"') < webHtml.indexOf('src="backup.js"'), 'workout store must load before backup module');
assert.ok(webHtml.indexOf('src="backup.js"') < webHtml.indexOf('src="workout-ui.js"'), 'backup module must load before app initialization');
assert.match(webHtml, /Backup\.restore\(localStorage,pendingBackup,backupModels\)/, 'restore UI must use the backup engine');
assert.match(webHtml, /backupConfirm/, 'restore must use the in-app confirmation dialog');
assert.doesNotMatch(webHtml, /confirm\(/, 'WebView UI must not depend on unsupported JavaScript confirm dialogs');
assert.match(webHtml, /del\.dataset\.armed!=='1'/, 'planner deletion must use explicit two-step in-page confirmation');
assert.equal(webBackup, androidBackup, 'backup.js web and Android copies must match');
assert.equal(webSw, androidSw, 'service worker web and Android copies must match');
assert.match(webSw, /backup\.js/, 'PWA offline cache must include backup.js');
assert.match(syncScript, /"backup\.js"/, 'canonical-to-Android sync list must include backup.js');
assert.match(webHtml, /const SECTION_NAMES=\['امروز','چک‌لیست','ژورنال','قوانین','پوزیشن','آمار','تحلیل'/,
  'the Reports subpage must use a distinct label from its parent navigation group');
assert.match(webHtml, /const GROUPS=.*name:'گزارش'/,
  'the top-level Reports destination must retain its parent label');
assert.doesNotMatch(webHtml, /const SECTION_NAMES=\[[^\]]*'گزارش'/,
  'the Reports parent label must not be repeated in the subnavigation');
assert.match(webHtml, /<section id="s5">[\s\S]*?<h2>خلاصه عملکرد<\/h2>/,
  'the Reports page heading must not repeat the navigation label');
assert.match(webHtml, /<section id="s6"><h2>تحلیل معاملات<\/h2>/,
  'the Analysis page heading must not repeat its navigation label');
assert.match(webSw, /const CACHE='lta-web-v4'/,
  'the service worker cache must be versioned to invalidate stale navigation markup');
