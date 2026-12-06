'use strict';

const fs = require('node:fs');
const assert = require('node:assert/strict');

const htmlPath = 'app/src/main/assets/index.html';
const html = fs.readFileSync(htmlPath, 'utf8');
const webHtml = fs.readFileSync('web/index.html', 'utf8');
const androidShell = fs.readFileSync('app/src/main/java/ir/trader/journal/MainActivity.java', 'utf8');
const nativeDashboard = fs.readFileSync('app/src/main/java/ir/trader/journal/NativeDashboard.java', 'utf8');
const nativePlanner = fs.readFileSync('app/src/main/java/ir/trader/journal/NativePlannerDashboard.java', 'utf8');
const nativeChecklist = fs.readFileSync('app/src/main/java/ir/trader/journal/NativeChecklistDashboard.java', 'utf8');
const nativePlannerCode = nativePlanner.replace(/\/\*[\s\S]*?\*\/|\/\/[^\n]*/g, '');
const nativeChecklistCode = nativeChecklist.replace(/\/\*[\s\S]*?\*\/|\/\/[^\n]*/g, '');
const nativeTrading = fs.readFileSync('app/src/main/java/ir/trader/journal/NativeTradingDashboard.java', 'utf8');
const nativeReports = fs.readFileSync('app/src/main/java/ir/trader/journal/NativeReportsDashboard.java', 'utf8');
const nativeTradeDialog = fs.readFileSync('app/src/main/java/ir/trader/journal/NativeTradeEntryDialog.java', 'utf8');
const nativeNumberParser = fs.readFileSync('app/src/main/java/ir/trader/journal/NativeNumberParser.java', 'utf8');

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

// Android's native shell owns primary navigation; the embedded document only
// exposes contextual sub-navigation and a narrow, explicit navigation bridge.
assert.match(html, /<section id="s5">\s*<h2>خلاصه عملکرد<\/h2>/,
  'the Reports subpage heading must describe its content rather than repeat the primary navigation label');
assert.match(html, /<section id="s6"><h2>تحلیل معاملات<\/h2>/,
  'the Analysis page heading must not repeat the native toolbar title');
assert.match(html, /SECTION_NAMES=\['امروز','چک‌لیست','ژورنال','قوانین','پوزیشن','آمار'/,
  'the reports subpage must not repeat the primary Reports destination label');
assert.match(html, /Native\.sectionChanged\(i\)/,
  'section changes must synchronize the native Android toolbar and bottom navigation');
assert.match(html, /window\.TraderApp=\{navigate:goSection/,
  'the native shell must use the explicit, bounded navigation bridge');

// Native Android shell must use drawn icons, touch feedback and semantic labels.
assert.match(androidShell, /class NavIcon extends View/,
  'bottom navigation must use purpose-drawn Android icons, not text glyphs');
assert.match(androidShell, /new RippleDrawable/,
  'native navigation items must provide Android touch feedback');
assert.match(androidShell, /setContentDescription\(NAV_LABELS\[i\]/,
  'native navigation items must expose accessible labels');
assert.match(androidShell, /label\.setText\(NAV_LABELS\[i\]\.substring\(NAV_LABELS\[i\]\.indexOf\('\\n'\) \+ 1\)\)/,
  'native navigation labels must split on an actual newline, not a literal backslash-n sequence');
assert.match(androidShell, /new TextView\[5\]/,
  'the five primary navigation destinations must remain available');
assert.match(androidShell, /46px!important/,
  'Android content controls must preserve comfortable touch targets');
assert.match(androidShell, /new NativeDashboard\(this, \(\) -> openHomeDetails\(\)\)/,
  'the Home destination must render a dedicated native dashboard');
assert.match(androidShell, /json\.length\(\) > 4096/,
  'the read-only dashboard bridge must reject oversized payloads');
assert.match(androidShell, /public void dashboard\(String json\)/,
  'the native bridge must accept a read-only dashboard snapshot');
assert.match(androidShell, /showingHomeDetails/,
  'the user must be able to open the existing editable WebView home details');
assert.match(nativeDashboard, /class NativeDashboard extends ScrollView/,
  'the Home screen must be a real Android view, not a WebView CSS skin');
assert.match(nativeDashboard, /پیگیری خواب/,
  'the native dashboard must expose the current sleep status');
assert.match(nativeDashboard, /جزئیات برنامه، خواب و چک‌لیست/,
  'the native dashboard must preserve access to existing editable features');
assert.match(androidShell, /currentSection == 0 && showingHomeDetails/,
  'Android Back from editable Home details must return to the native dashboard');
assert.match(html, /Native\.dashboard\(JSON\.stringify\(data\)\)/,
  'the web layer must send a live read-only dashboard snapshot');
assert.match(html, /clock:read\('clock'\).*date:read\('todayDate'\).*market:read\('state'\)/,
  'native dashboard data must come from the current Tehran clock, date and market state');
assert.match(androidShell, /new NativePlannerDashboard\(this, \(\) -> openPlannerDetails\(\),[\s\S]*?updatePlannerDone/,
  'the Program destination must render a dedicated native planner overview');
assert.match(androidShell, /public void planner\(String json\)/,
  'the native planner bridge must accept a schedule snapshot');
assert.match(androidShell, /currentSection == 7 && showingPlannerDetails/,
  'Android Back from editable planner details must return to the native planner overview');
assert.match(nativePlanner, /class NativePlannerDashboard extends ScrollView/,
  'the Program overview must use a native Android ScrollView');
assert.match(nativePlanner, /CheckBox/,
  'Native Planner completion must use real Android CheckBox controls');
assert.match(nativePlanner, /setOnCheckedChangeListener/,
  'Native Planner checkboxes must invoke a controlled callback');
assert.match(nativePlanner, /setDoneState\(String taskKey, boolean done\)/,
  'Native Planner must be able to revert a failed persistence callback');
assert.match(nativeChecklist, /setItemChecked\(String groupId, int itemIndex, boolean checked\)/,
  'Native Checklist must be able to revert a failed persistence callback');
assert.match(html, /nativeChecklistWriteSucceeded=sto\(key,st\)/,
  'checklist storage failure must be returned to the native caller');
assert.match(html, /if\(!nativeChecklistWriteSucceeded\)\{st\[i\]=!next;c\.checked=!next;return\}/,
  'checklist UI must roll back when localStorage rejects a change');
assert.match(androidShell, /nativeChecklistDashboard\.setItemChecked\(groupId, itemIndex, !checked\)[\s\S]*?Toast\.makeText/,
  'MainActivity must revert and report a failed native checklist save');
assert.match(androidShell, /nativePlannerDashboard\.setDoneState\(taskKey, !checked\)[\s\S]*?Toast\.makeText/,
  'MainActivity must revert and report a failed native planner save');
assert.match(html, /if\(!sto\('rtst'\+day,statuses\)\)\{sto\('rtd'\+day,oldDone\);return false\}/,
  'planner persistence must roll back the first daily key if the second write fails');
assert.match(nativePlanner, /validStatus\(task\.optString\("status"/,
  'Native Planner must validate the existing status vocabulary');
assert.doesNotMatch(nativePlannerCode, /SharedPreferences|localStorage/,
  'Native Planner must not create an independent persistence path');
assert.match(androidShell, /pending\.put\("key", taskKey\)[\s\S]*?applyNativePlannerDone\(\)/,
  'MainActivity must pass planner values through the bridge, not JavaScript source interpolation');
assert.match(androidShell, /public String consumePlannerDone\(\)/,
  'the planner bridge must expose a one-shot pending payload consumer');
assert.match(html, /applyNativePlannerDone:\(\)=>[\s\S]*?Native\.consumePlannerDone\(\)[\s\S]*?setPlannerDone\(p\.key,p\.checked\)/,
  'the web layer must parse native planner payloads as data');
assert.match(html, /setPlannerDone:\(key,checked\)=>[\s\S]*?sto\('rtd'\+day,done\)[\s\S]*?sto\('rtst'\+day,statuses\)/,
  'Native Planner completion must use the existing daily completion and status keys');
assert.match(html, /status:Planner\.normalizeStatus\(statuses\[x\[5\]\],!!done\[x\[5\]\]\)/,
  'the native planner snapshot must include the current stored status');
assert.match(html, /if\(!nativePlannerUpdatePending\)syncNativePlanner\(\)/,
  'native planner-originated toggles must not rebuild the native view recursively');
assert.match(html, /lastNativePlannerPayload[\s\S]*?if\(!suppressSend\)Native\.planner\(json\)/,
  'native-originated planner updates must refresh the payload cache without rebuilding the screen');
assert.match(html, /finally\{nativePlannerUpdatePending=false;syncNativePlanner\(true\)\}/,
  'native planner completion must update the cached snapshot after persisting');
assert.match(html, /S=rows\.map\(x=>\{const key=Planner\.taskKey\(x\);return\[x\[0\],x\[2\],x\[4\],x\[3\],x\[1\],key,Planner\.normalizeStatus/,
  'the planner snapshot must carry a stable task key and normalized status');
assert.match(androidShell, /new NativeChecklistDashboard\(this, \(\) -> openChecklistDetails\(\),/,
  'the Checklist destination must render a dedicated native dashboard');
assert.match(androidShell, /public void checklist\(String json\)/,
  'the native checklist bridge must accept a bounded read-only snapshot');
assert.match(androidShell, /currentSection == 1 && showingChecklistDetails/,
  'Android Back from editable checklist details must return to the native checklist overview');
assert.match(nativeChecklist, /class NativeChecklistDashboard extends ScrollView/,
  'the Checklist overview must use native Android views');
assert.match(nativeChecklist, /باز کردن و ویرایش چک‌لیست‌ها/,
  'the native checklist must provide access to existing editable controls');
assert.match(nativeChecklist, /CheckBox/,
  'native checklist items must use real Android CheckBox controls');
assert.match(nativeChecklist, /setOnCheckedChangeListener/,
  'native checklist toggles must invoke a controlled callback');
assert.match(nativeChecklist, /refreshProgress\(\)/,
  'native checklist progress must update immediately after a toggle');
assert.doesNotMatch(nativeChecklistCode, /SharedPreferences|localStorage/,
  'native checklist must not create an independent persistence path');
assert.match(androidShell, /new NativeChecklistDashboard\(this, \(\) -> openChecklistDetails\(\),[\s\S]*?updateChecklistItem/,
  'the native checklist must be wired to the bounded JavaScript update callback');
assert.match(androidShell, /groupId\.matches\("c\[0-5\]"\)[\s\S]*?itemIndex >= 30/,
  'the Android callback must restrict group IDs and item indexes');
assert.match(androidShell, /pending\.put\("groupId", groupId\)[\s\S]*?applyNativeChecklistItem\(\)/,
  'MainActivity must pass checklist values through the bridge, not JavaScript source interpolation');
assert.match(androidShell, /public String consumeChecklistItem\(\)/,
  'the checklist bridge must expose a one-shot pending payload consumer');
assert.match(html, /applyNativeChecklistItem:\(\)=>[\s\S]*?Native\.consumeChecklistItem\(\)[\s\S]*?setChecklistItem\(p\.groupId,p\.index,p\.checked\)/,
  'the web layer must parse native checklist payloads as data');
assert.match(html, /setChecklistItem:\(groupId,index,checked\)=>[\s\S]*?dispatchEvent\(new Event\('change'/,
  'native checkbox changes must dispatch the existing WebView change handler');
assert.match(html, /const items=inputs\.map\(\(input,index\)=>\(\{index,label:/,
  'the read-only snapshot must carry stable checkbox indexes');
assert.match(html, /if\(!nativeChecklistUpdatePending\)syncNativeChecklist\(\)/,
  'native-originated changes must not rebuild the checkbox view recursively');
assert.match(nativeChecklist, /sections\.length\(\) > 6/,
  'the native checklist must reject an unexpected number of groups');
assert.match(nativeChecklist, /validatedItems > 100/,
  'the native checklist must reject excessive item payloads');
assert.match(nativeChecklist, /label\.length\(\) > 180/,
  'the native checklist must bound individual item labels');
assert.ok(nativeChecklist.indexOf('groups.removeAllViews()') > nativeChecklist.indexOf('if (sections == null || sections.length() > 6)'),
  'the native checklist must validate payloads before replacing the last valid snapshot');
assert.match(html, /c\.onchange=\(\)=>\{const next=c\.checked;st\[i\]=next;nativeChecklistWriteSucceeded=sto\(key,st\);if\(!nativeChecklistWriteSucceeded\)\{st\[i\]=!next;c\.checked=!next;return\}up\(\);if\(!nativeChecklistUpdatePending\)syncNativeChecklist\(\)\}/,
  'changing a checklist checkbox must refresh the native overview immediately');
assert.match(html, /\$\('r1'\)\.onclick=\(\)=>\{r1\(\);r2\(\);syncNativeChecklist\(\)\}/,
  'resetting entry and management checklists must refresh the native overview');
assert.match(html, /function syncNativeChecklist\(\)[\s\S]*?Native\.checklist\(json\)/,
  'the web layer must send a bounded live checklist snapshot to the native dashboard');
assert.match(html, /if\(i===1\)syncNativeChecklist\(\)/,
  'opening the Checklist destination must refresh its native snapshot');
assert.match(nativePlanner, /مدیریت فعالیت‌ها و نمای هفتگی/,
  'the native planner overview must preserve access to editable activities and weekly view');
assert.match(html, /function syncNativePlanner\(suppressSend\)[\s\S]*?if\(!suppressSend\)Native\.planner\(json\)/,
  'the native planner must receive the current schedule through the bounded bridge');
assert.match(androidShell, /sectionChanged\(int section\)/,
  'the native shell must expose the section synchronization bridge');
assert.match(androidShell, /new NativeTradingDashboard\(this, \(\) -> openTradingDetails\(\),[\s\S]*?openNativeTradeDialog/,
  'the Trading destination must render a dedicated native dashboard');
assert.match(androidShell, /public void trading\(String json\)/,
  'the native trading bridge must accept a bounded snapshot');
assert.match(androidShell, /currentSection == 2 && showingTradingDetails/,
  'Android Back from editable trading details must return to the native trading overview');
assert.match(nativeTrading, /class NativeTradingDashboard extends ScrollView/,
  'the Trading overview must use native Android views');
assert.match(nativeTrading, /ثبت معامله جدید/,
  'the Native Trading dashboard must expose a quick journal-entry action');
assert.match(nativeTrading, /onNewTrade\.run\(\)/,
  'the quick journal action must invoke its native dialog callback');
assert.match(nativeTradeDialog, /NativeNumberParser\.parse\(/,
  'the native trade form must parse required numbers with the locale-tolerant parser');
assert.match(nativeTradeDialog, /NativeNumberParser\.parseOptionalNonNegative\(/,
  'the native trade form must parse optional numbers with the same parser');
assert.match(nativeNumberParser, /\\u06F0/,
  'the numeric parser must normalize Persian digits');
assert.match(nativeNumberParser, /\\u0660/,
  'the numeric parser must normalize Arabic-Indic digits');
assert.match(nativeNumberParser, /\\u066B/,
  'the numeric parser must normalize the Arabic decimal separator');
assert.match(nativeNumberParser, /parseOptionalNonNegative/,
  'the numeric parser must preserve the optional non-negative field contract');
assert.match(nativeTradeDialog, /class NativeTradeEntryDialog/,
  'the manual journal form must be a dedicated native dialog');
assert.match(nativeTradeDialog, /این فرم فقط ژورنال دستی را ثبت می‌کند/,
  'the native form must explicitly state that it only records a journal entry');
assert.doesNotMatch(nativeTradeDialog, /OrderSend|trade\\.Buy|PositionOpen|PositionClose/,
  'the native journal dialog must not add MT5 order or position commands');
assert.match(androidShell, /private void openNativeTradeDialog\(\)[\s\S]*?new NativeTradeEntryDialog/,
  'MainActivity must open the native manual journal dialog');
assert.match(androidShell, /private void saveNativeTrade\(JSONObject payload, NativeTradeEntryDialog\.SaveCallback callback\)/,
  'MainActivity must expose the callback-based native journal save method');
assert.match(androidShell, /pendingNativeTrade = payload\.toString\(\)[\s\S]*?applyNativeTrade\(\)/,
  'MainActivity must transfer journal payloads through the bridge without interpolating them into JavaScript');
assert.match(androidShell, /callback\.onResult\(saved\)/,
  'native journal save must report the actual JavaScript persistence result');
assert.match(androidShell, /public String consumeNativeTrade\(\)/,
  'the native trade bridge must expose a one-shot pending payload consumer');
assert.match(html, /applyNativeTrade:\(\)=>[\s\S]*?Native\.consumeNativeTrade\(\)[\s\S]*?saveTrade\(p\)/,
  'the web layer must parse native trade payloads as data');
assert.match(html, /saveTrade:p=>[\s\S]*?\$\('sv'\)\.click\(\)/,
  'Native journal data must be saved through the existing WebView save handler');
assert.match(html, /const next=J\.filter\(q=>q\.t!==EID\);next\.push\(e\);next\.sort[\s\S]*?const ok=sto\('journal',next\);if\(!ok\)[\s\S]*?return\}J=next/,
  'journal storage failure must not mutate in-memory trades or clear the form');
assert.match(nativeTrading, /باز کردن فرم کامل ترید و تصاویر/,
  'the native trading dashboard must preserve access to existing trade forms');
assert.match(nativeTrading, /open\.length\(\) > 10 \|\| recent\.length\(\) > 5/,
  'the native trading dashboard must bound open and recent trade lists');
assert.match(html, /function syncNativeTrading\(\)[\s\S]*?Native\.trading\(json\)/,
  'the web layer must send a bounded live trading snapshot');
assert.match(html, /if\(i===2\)syncNativeTrading\(\)/,
  'opening the Trading destination must refresh its native snapshot');
assert.match(html, /render=function\(\)\{_r\(\);rep\(\);goals\(\);syncNativeTrading\(\);syncNativeReports\(\)\}/,
  'journal updates must refresh the native trading dashboard');
assert.match(androidShell, /new NativeReportsDashboard\(this, \(\) -> openReportsDetails\(\)\)/,
  'the Reports destination must render a dedicated native dashboard');
assert.match(androidShell, /public void reports\(String json\)/,
  'the native reports bridge must accept a bounded snapshot');
assert.match(androidShell, /currentSection == 5 && showingReportsDetails/,
  'Android Back from detailed reports must return to the native reports overview');
assert.match(nativeReports, /class NativeReportsDashboard extends ScrollView/,
  'the Reports overview must use native Android views');
assert.match(nativeReports, /باز کردن گزارش کامل و تحلیل‌ها/,
  'the native reports dashboard must preserve access to detailed reports');
assert.match(html, /function syncNativeReports\(\)[\s\S]*?Native\.reports\(json\)/,
  'the web layer must send a bounded live reports snapshot');
assert.match(html, /if\(i===5\)syncNativeReports\(\)/,
  'opening the Reports destination must refresh its native snapshot');
assert.match(androidShell, /if \(saved\) web.evaluateJavascript\("if\(window\.TraderApp\)\{window\.TraderApp\.navigate\(2\);\}", null\);/,
  'saving a native journal entry must refresh the existing Trading section without resetting navigation to Home');
assert.doesNotMatch(androidShell, /if \(saved\) web\.evaluateJavascript\("if\(window\.TraderApp\)window\.TraderApp\.syncNative\(\);", null\);/,
  'saving a native journal entry must not invoke the full initial native sync, which resets the active section');

assert.match(html, /syncNativeTrading\(\);syncNativeReports\(\)/,
  'journal changes must refresh both native trading and reports dashboards');

console.log('Static HTML/CSS and Android native-shell checks passed.');


// Workout persistence must be loaded before the UI and kept identical in the
// canonical Web source, Android mirror and offline PWA cache.
const webStore = fs.readFileSync('web/workout-store.js', 'utf8');
const androidStore = fs.readFileSync('app/src/main/assets/workout-store.js', 'utf8');
const webUi = fs.readFileSync('web/workout-ui.js', 'utf8');
const androidUi = fs.readFileSync('app/src/main/assets/workout-ui.js', 'utf8');
const webSw = fs.readFileSync('web/sw.js', 'utf8');
const androidSw = fs.readFileSync('app/src/main/assets/sw.js', 'utf8');
const syncScript = fs.readFileSync('scripts/sync_web_to_android.py', 'utf8');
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
const webBackup = fs.readFileSync('web/backup.js', 'utf8');
const androidBackup = fs.readFileSync('app/src/main/assets/backup.js', 'utf8');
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
assert.match(webSw, /const CACHE='lta-web-v6'/,
  'the service worker cache must be versioned to invalidate stale navigation markup');

 
// Dedicated Settings destination and independently enforced MT5 notification ingestion.
const mtListenerSource = fs.readFileSync('app/src/main/java/ir/trader/journal/MtListener.java', 'utf8');
assert.match(webHtml, /<section id="s10">[\s\S]*?تنظیمات برنامه[\s\S]*?id="mtperm"/,
  'Settings must expose the Android Notification Listener access control');
assert.match(webHtml, /<section id="s10">[\s\S]*?id="mton"/,
  'Settings must expose the MT5 Auto Journal switch');
assert.match(webHtml, /const SECTION_NAMES=\[[^\]]*'تنظیمات'/,
  'Settings must be available as a dedicated navigation destination');
assert.match(webHtml, /const GROUPS=.*name:'تنظیمات',sections:\[10\]/,
  'Settings must have its own top-level navigation group');
assert.match(androidShell, /settingsButton\.setOnClickListener\(v -> navigateToSection\(10\)\)/,
  'Native toolbar must provide a direct Settings entry point');
assert.match(androidShell, /if \(section == 10\) refreshNativeSettingsDashboard\(\)/,
  'opening Native Settings must refresh the current permission and MT5 queue state');
assert.match(androidShell, /public boolean notificationsAllowed\(\)/,
  'Settings must read the real Android notification permission state');
assert.match(androidShell, /public void setAutoJournalEnabled\(boolean enabled\)/,
  'Native bridge must persist the Auto Journal ingestion switch');
assert.match(mtListenerSource, /AutoJournalSettings\.shouldCollectNotifications\(true, settings::getBoolean\)/,
  'MT5 listener must enforce explicit consent after Android grants listener access');
assert.doesNotMatch(webHtml, /Native\.setAutoJournalEnabled\(!cfg\.mtoff\)/,
  'WebView startup must not write Auto Journal state or silently grant consent');
assert.match(webHtml, /function refreshSettingsStatus\(/,
  'Settings permission statuses must refresh after returning from Android settings');

 
// First-run setup must be resumable, editable later and must not trigger permissions automatically.
assert.match(webHtml, /id="welcomeFlow"[^>]*role="dialog"/, 'fresh installs must have a dedicated welcome dialog');
assert.match(webHtml, /const WELCOME_KEY='lta\.onboarding\.v1'/, 'onboarding progress must have a stable local key');
assert.match(webHtml, /localStorage\.setItem\(WELCOME_KEY\+\'.step\'/, 'wizard progress must survive process restart');
assert.match(webHtml, /settingsOnboarding/, 'completed onboarding must be editable again from Settings');
assert.match(webHtml, /welcomeNotify/, 'initial setup must capture notification preference without requesting permission');
assert.match(androidShell, /public void setOnboardingVisible\(boolean visible\)/, 'Android shell must hide native chrome while the welcome screen is active');
assert.doesNotMatch(androidShell, /web\.loadUrl\("https:\/\/" \+ HOST \+ "\/index\.html"\);\s*askNotifications\(\);/,
  'Android must not request notification permission automatically on every launch');

 
// Health Connect integration is read-only and sleep-scoped.
const healthBridgeSource = fs.readFileSync('app/src/main/java/ir/trader/journal/HealthConnectBridge.kt', 'utf8');
const healthManifest = fs.readFileSync('app/src/main/AndroidManifest.xml', 'utf8');
assert.match(webHtml, /id="healthConnectPermission"/, 'Settings must expose Health Connect permission management');
assert.match(webHtml, /id="healthConnectSync"/, 'Settings must expose an explicit sleep import action');
assert.match(webHtml, /Sleep\.importSessions\(sleepLogStore\(\),records\)/, 'Health Connect records must use the validated sleep import model');
assert.match(healthBridgeSource, /HealthPermission\.getReadPermission\(SleepSessionRecord::class\)/, 'Health Connect access must be limited to read-only sleep sessions');
assert.doesNotMatch(healthBridgeSource, /getWritePermission/, 'Health Connect must not request write permissions');
assert.match(healthManifest, /android\.permission\.health\.READ_SLEEP/, 'Manifest must declare only the sleep read permission');

assert.match(webHtml, /id="healthConnectAuto"/, 'Settings must expose an opt-in foreground Health Connect sync toggle');
assert.match(webHtml, /let healthConnectPermissionGranted=false/,
  'Health Connect UI must retain the last confirmed permission state separately from read errors');
assert.match(webHtml, /sync\.disabled=!healthConnectPermissionGranted/,
  'transient import errors must leave retry enabled when permission remains granted');
assert.match(webHtml, /if\(status==='granted'\)healthConnectPermissionGranted=true/,
  'a successful permission check must enable Health Connect sync');
assert.match(webHtml, /cfg\.healthConnectAutoSync&&cfg\.healthConnectLastSync!==dk\(Date\.now\(\)\)/, 'Health Connect auto sync must be opt-in and limited to once per local day');
assert.match(webHtml, /Native\.importHealthSleep\(\)/, 'Health Connect import must be triggered through the native bridge');

const nativeSettingsSource = fs.readFileSync('app/src/main/java/ir/trader/journal/NativeSettingsDashboard.java', 'utf8');
assert.match(nativeSettingsSource, /class NativeSettingsDashboard extends ScrollView/, 'Android Settings must be a native screen, not a WebView section');
assert.match(androidShell, /boolean showNativeSettings = currentSection == 10/, 'Android shell must route Settings to the native dashboard');
assert.match(androidShell, /nativeSettingsDashboard\.setVisibility\(showNativeSettings \? View\.VISIBLE : View\.GONE\)/, 'Native Settings dashboard must be shown for the Settings destination');
assert.match(nativeSettingsSource, /onAutoJournalChanged/, 'Native Settings Auto Journal switch must be actionable');
assert.match(nativeSettingsSource, /onHealthAutoSyncChanged/, 'Native Settings Health auto-sync switch must be actionable');
assert.match(webHtml, /setMtAutoJournalEnabled:enabled/, 'Native and WebView Auto Journal settings must share one state update');
assert.match(webHtml, /setHealthConnectAutoSync:enabled/, 'Native and WebView Health auto-sync settings must share one state update');

assert.match(androidShell, /public boolean isAutoJournalEnabled/, 'Native Auto Journal preference must be readable before WebView initialization');
assert.match(androidShell, /public boolean isHealthAutoSyncEnabled/, 'Native Health auto-sync preference must be readable before WebView initialization');
assert.match(androidShell, /setAutoJournalEnabledNative/, 'Native settings switch must persist before forwarding to WebView');
assert.match(androidShell, /setHealthAutoSyncEnabledNative/, 'Native health switch must persist before forwarding to WebView');

assert.match(androidShell, /if \(visible\) \{\s*showingHomeDetails = true;\s*updateNativeNavigation\(currentSection\);/,
  'Fresh-install welcome must bring the WebView wizard above the native dashboard before hiding native chrome');
assert.match(androidShell, /public void finishOnboarding\(\)/, 'Finishing or skipping onboarding must restore the native home shell');

assert.match(androidShell, /manageAppNotifications\(\)/, 'Native app-notification button must open/request a real Android permission screen');
assert.match(androidShell, /Settings\.ACTION_APP_NOTIFICATION_SETTINGS/, 'Granted notification permission must remain manageable from Android Settings');


// Health Connect implementation errors must never be forwarded to UI/JavaScript.
// Exception text can contain implementation or provider details; expose only
// stable, localized recovery guidance.
const healthErrorMethodsStart = androidShell.indexOf('private void refreshHealthConnectStatus()');
const healthErrorMethodsEnd = androidShell.indexOf('private boolean hasAccess()', healthErrorMethodsStart);
assert.ok(healthErrorMethodsStart >= 0 && healthErrorMethodsEnd > healthErrorMethodsStart,
  'Health Connect status/import methods must remain discoverable for error-safety checks');
const healthErrorMethods = androidShell.slice(healthErrorMethodsStart, healthErrorMethodsEnd);
assert.doesNotMatch(healthErrorMethods,
  /sendHealthConnectStatus\("error"[^;]*\+\s*error\b/,
  'Health Connect exception details must not be concatenated into UI status messages');
assert.match(healthErrorMethods,
  /بررسی مجوز خواب ناموفق بود\. دوباره تلاش کن\./,
  'permission failures must expose generic Persian recovery guidance');
assert.match(healthErrorMethods,
  /خواندن اطلاعات خواب ناموفق بود\. دوباره تلاش کن\./,
  'sleep-read failures must expose generic Persian recovery guidance');



// Native Settings > Sleep must reveal the editable WebView before scrolling.
// Calling navigateToSection(0) here would reset showingHomeDetails=false and
// leave every sleep control behind the native Home dashboard.
const sleepSettingsStart = androidShell.indexOf('private void openSleepSettings()');
const sleepSettingsEnd = androidShell.indexOf('private void refreshHealthConnectStatus()', sleepSettingsStart);
assert.ok(sleepSettingsStart >= 0 && sleepSettingsEnd > sleepSettingsStart,
  'MainActivity must keep a dedicated Native Settings sleep-navigation handler');
const sleepSettingsMethod = androidShell.slice(sleepSettingsStart, sleepSettingsEnd);
assert.match(sleepSettingsMethod, /showingHomeDetails\s*=\s*true/,
  'opening sleep settings must explicitly request editable Home details');
assert.match(sleepSettingsMethod, /updateNativeNavigation\(0\)/,
  'opening sleep settings must reveal the WebView through native navigation state');
const sleepSettingsExecutable = sleepSettingsMethod
  .replace(/\/\*[\s\S]*?\*\//g, '')
  .replace(/\/\/.*$/gm, '');
assert.doesNotMatch(sleepSettingsExecutable, /navigateToSection\(0\)/,
  'sleep navigation must not execute the helper that resets showingHomeDetails');
assert.match(sleepSettingsMethod, /sleep-panel/,
  'opening sleep settings must scroll to the actual sleep panel');

const sleepUiStart = html.indexOf('function renderSleep(');
assert.ok(sleepUiStart >= 0,
  'sleep UI must expose its render and action handlers');
const sleepUi = html.slice(sleepUiStart);
for (const id of ['sleepDate', 'sleepBedtime', 'sleepWakeTime', 'sleepReminder', 'sleepQuality', 'sleepNotes', 'sleepSave']) {
  assert.match(html, new RegExp('id="' + id + '"'),
    'sleep UI must keep the ' + id + ' control');
}
assert.match(sleepUi, /\$\('sleepStart'\)\.onclick\s*=\s*sleepStartNow/,
  'Start Sleep must be connected to the sleep-start action');
assert.match(sleepUi, /\$\('sleepWake'\)\.onclick\s*=\s*sleepWakeNow/,
  'Record Wake must be connected to the wake action');
assert.match(sleepUi, /\$\('sleepSave'\)\.onclick\s*=\s*saveManualSleep/,
  'manual sleep save must be connected to its persistence action');
assert.match(sleepUi, /\$\('sleepReminder'\)\.onchange/,
  'sleep reminder changes must persist and refresh alarms');


const autoJournalPolicySource = fs.readFileSync('app/src/main/java/ir/trader/journal/AutoJournalSettings.java', 'utf8');

assert.equal(html, fs.readFileSync('web/index.html', 'utf8'), 'Android WebView assets must mirror the canonical web app exactly');
const webTradeRules = fs.readFileSync('web/trade.js', 'utf8');
const androidTradeRules = fs.readFileSync('app/src/main/assets/trade.js', 'utf8');
assert.equal(androidTradeRules, webTradeRules, 'Web and Android TradeRules must remain byte-identical');
const tradeSyncSource = fs.readFileSync('scripts/sync_web_to_android.py', 'utf8');
assert.ok(tradeSyncSource.includes('"trade.js"'), 'trade.js must be included in canonical Web-to-Android asset synchronization');

assert.match(autoJournalPolicySource, /return listenerPermissionGranted && isEnabled\(preferenceReader\)/,
  'MT5 ingestion must require both listener permission and explicit consent');
assert.match(androidShell, /putBoolean\(AutoJournalSettings\.CONSENT_KEY, true\)[\s\S]*?putBoolean\("auto_journal", enabled\)/,
  'only an explicit setting change may persist Auto Journal consent');
assert.match(mtListenerSource, /AutoJournalSettings\.shouldCollectNotifications\(true, settings::getBoolean\)/,
  'the Android notification listener must default to no ingestion without explicit consent');
const autoJournalSetterStart = androidShell.indexOf('private void setAutoJournalEnabledNative(');
const autoJournalSetterEnd = androidShell.indexOf('private void confirmClearPendingMtNotifications()', autoJournalSetterStart);
assert.ok(autoJournalSetterStart >= 0 && autoJournalSetterEnd > autoJournalSetterStart,
  'MainActivity must keep a dedicated Auto Journal preference writer');
assert.doesNotMatch(androidShell.slice(autoJournalSetterStart, autoJournalSetterEnd), /putString\("q"/,
  'turning Auto Journal off must never clear or rewrite the stored notification queue');
assert.match(androidShell, /setPositiveButton\("پاک‌سازی"[\s\S]*?shouldClearQueue\(true\)[\s\S]*?putString\("q", "\[\]"\)/,
  'the notification queue may be cleared only from the explicit confirmation action');
assert.match(nativeSettingsSource, /void onClearPendingQueue\(\)/,
  'the Native Settings screen must expose a separate queue-clear action');
assert.match(nativeSettingsSource, /mtQueueStatus[\s\S]*?clearQueueButton/,
  'Native Settings must display queue count and provide a distinct clear control');
assert.match(androidShell, /queue\.length\(\), lastReceivedAt/,
  'Native Settings must receive queue count and last received notification time');
assert.doesNotMatch(html, /Native\.setAutoJournalEnabled\(!cfg\.mtoff\)/,
  'loading the WebView settings must not write a preference and accidentally grant consent');

const mtPackagePolicySource = fs.readFileSync('app/src/main/java/ir/trader/journal/MtNotificationPackagePolicy.java', 'utf8');
assert.match(mtListenerSource, /MtQueuePolicy\.AppendResult add\(/,
  'MT5 queue append method must keep the expected signature');
assert.match(mtListenerSource, /MtNotificationPackagePolicy\.isSupported\(packageName\)/,
  'MT5 listener must use the exact supported package allowlist');
assert.doesNotMatch(mtListenerSource, /pkg\.contains\(['"]metaquotes|pkg\.contains\(['"]metatrader/,
  'MT5 listener must not trust package-name substring matches');
assert.match(mtPackagePolicySource, /net\.metaquotes\.metatrader5[\s\S]*net\.metaquotes\.metatrader4/,
  'the package policy must explicitly enumerate the official MT5 and MT4 Android packages');


// MT5 reconnect and persistent event deduplication must not re-ingest old notifications.
const mtReconcilerSource = fs.readFileSync('app/src/main/assets/mt.js', 'utf8');
assert.match(mtReconcilerSource, /exact\.length===1[\s\S]*?exact\.length>1\?null/,
  'position modifications must never select the first of multiple exact candidates');
assert.match(mtReconcilerSource, /exactVolume\.length===1[\s\S]*?exactVolume\.length>1\?null/,
  'close events must require a unique exact-volume candidate');
assert.match(mtReconcilerSource, /const q=exactVolume[\s\S]*?largerVolume\.length===1[\s\S]*?:null;/,
  'an oversized exit must not fall back to mutating the only smaller open position');
assert.match(mtReconcilerSource, /largerVolume\.length===1\?largerVolume\[0\]:null/,
  'partial closes must require a unique larger-volume candidate');
assert.match(mtReconcilerSource, /تطبیق یکتا ممکن نیست؛ خروج به بررسی دستی نیاز دارد و اعمال نشد/,
  'ambiguous exits must be held for manual review without mutating positions');
const mtDeduplicatorSource = fs.readFileSync('app/src/main/java/ir/trader/journal/MtNotificationDeduplicator.java', 'utf8');
const mtListenerExecutable = mtListenerSource
  .replace(/\/\*[\s\S]*?\*\//g, '')
  .replace(/\/\/.*$/gm, '');
assert.doesNotMatch(mtListenerExecutable, /getActiveNotifications\s*\(/,
  'listener reconnect must not replay all currently active historical notifications');
assert.match(mtListenerSource, /MtNotificationDeduplicator\.fingerprint\(/,
  'each supported notification must use the stable event fingerprint');
assert.match(mtListenerSource, /putString\("seen", seen\.toString\(\)\)[\s\S]*?\.commit\(\)/,
  'queue payload and persistent dedupe ledger must be committed together');
assert.match(mtListenerSource, /MtQueuePolicy\.isFull\(queue\.length\(\)\)/,
  'a full MT5 queue must apply backpressure instead of evicting old records');
assert.doesNotMatch(mtListenerSource, /Math\.max\(0,\s*queue\.length\(\)\s*-\s*KEEP\s*\+\s*1\)/,
  'queue overflow must never silently discard the oldest pending journal event');
assert.match(mtListenerSource, /AppendResult\.QUEUE_FULL[\s\S]*?صف ژورنال پر است/,
  'queue-full state must be visible to the user');
assert.match(mtListenerSource, /AppendResult\.STORAGE_FAILURE[\s\S]*?خطای ذخیره ژورنال/,
  'SharedPreferences commit failure must be visible to the user');
assert.match(mtListenerSource, /MtQueuePolicy\.fromCommit\(committed\)/,
  'the result of SharedPreferences.commit must control the append result');
assert.match(mtListenerSource, /KEEP_SEEN\s*=\s*2000/,
  'persistent dedupe history must have a bounded retention limit');
assert.match(mtDeduplicatorSource, /DEAL\s*=\s*Pattern\.compile/,
  'deal identity must use the stable MetaTrader deal number');
assert.match(mtDeduplicatorSource, /ORDER\s*=\s*Pattern\.compile/,
  'order identity must use the stable MetaTrader order number');


// Health Connect pagination and timezone-safe import must never silently truncate or guess local time.
const healthPaginationSource = fs.readFileSync('app/src/main/java/ir/trader/journal/HealthConnectPagination.kt', 'utf8');
const sleepModuleSource = fs.readFileSync('app/src/main/assets/sleep.js', 'utf8');
const healthMapStart = sleepModuleSource.indexOf('function mapHealthConnectSession(');
const healthMapEnd = sleepModuleSource.indexOf('function importSessions(', healthMapStart);
assert.ok(healthMapStart >= 0 && healthMapEnd > healthMapStart,
  'Health Connect source mapping must remain an isolated pure function');
assert.doesNotMatch(sleepModuleSource.slice(healthMapStart, healthMapEnd), /Asia\/Tehran/,
  'new Health Connect records must never guess Tehran time when offsets are missing');
assert.match(healthBridgeSource, /HealthConnectPagination\.readAllPages/,
  'Health Connect must read every page through the bounded pagination helper');
assert.match(healthBridgeSource, /pageToken\s*=\s*pageToken/,
  'Health Connect requests must pass the previous response page token');
assert.match(healthBridgeSource, /readInProgress\.compareAndSet\(false, true\)/,
  'Health Connect must reject overlapping imports');
assert.match(healthBridgeSource, /catch \(_: TimeoutCancellationException\)/,
  'Health Connect timeouts must surface as controlled failures');
assert.match(healthPaginationSource, /MAX_PAGES\s*=\s*20/,
  'Health Connect pagination must have a bounded page count');
assert.match(healthPaginationSource, /MAX_RECORDS\s*=\s*PAGE_SIZE\s*\*\s*MAX_PAGES/,
  'Health Connect pagination must have a bounded record count');
assert.match(healthPaginationSource, /isNotEmpty\(\)/,
  'only an empty page token may terminate pagination');
assert.match(healthPaginationSource, /MAX_RECORDS/,
  'Health Connect pagination must reject excessive record counts');
assert.match(healthBridgeSource, /withContext\(Dispatchers\.Main\)/,
  'Health Connect callbacks must be delivered on the UI thread');
assert.match(androidShell, /else if \("permission_required"\.equals\(status\)[\s\S]*?healthConnectReadPermission = false/,
  'transient Health Connect read errors must not erase a still-granted permission');
assert.doesNotMatch(androidShell, /catch \(Exception ignored\) \{ \}\s*\}\s*if \(web != null\)/,
  'Health Connect serialization failures must not silently drop records');
assert.match(fs.readFileSync('tests/sleep.js', 'utf8'), /if\(failed\)process\.exitCode=1;\s*$/,
  'all sleep import regression tests must run before the test process sets its exit code');
assert.match(healthPaginationSource, /seenTokens\.add\(nextToken\)/,
  'repeated page tokens must fail rather than loop');
assert.match(sleepModuleSource, /function mapHealthConnectSession\(/,
  'sleep import must have a pure timezone-aware mapping function');
assert.match(sleepModuleSource, /new Date\(epochMs\+offsetSeconds\*1000\)/,
  'Health Connect local time must derive from the source record offset');
assert.match(sleepModuleSource, /elapsedMs<60\*1000/,
  'Health Connect must reject records shorter than one minute');
assert.match(sleepModuleSource, /elapsedMs>24\*60\*60\*1000/,
  'Health Connect import must reject sessions longer than the documented limit');
assert.match(sleepModuleSource, /x\.startEpochMs===entry\.startEpochMs&&x\.endEpochMs===entry\.endEpochMs/,
  'exact interval duplicates must be counted as duplicates even across source ids');
assert.match(sleepModuleSource, /legacyTimeMapping/,
  'previously imported offset-less records must be preserved and visibly marked for review');
assert.match(sleepModuleSource, /rows\.sort\(\(a,b\)=>\(Number\(b&&b\.endEpochMs\)-Number\(b&&b\.startEpochMs\)\)/,
  'overlapping records must prefer the longest complete session rather than the latest start');
assert.match(healthBridgeSource, /catch \(_:\s*SecurityException\)[\s\S]*?permission_required/,
  'permission revocation during a later page must be surfaced as permission-required');
assert.match(androidShell, /"permission_required"\.equals\(error\)[\s\S]*?دسترسی خواب در Health Connect هنگام خواندن لغو شد/,
  'permission revocation must update the Native permission state and user guidance');
assert.match(webHtml, /legacyTimeMapping\?['"]Health Connect · نیازمند بازبینی زمان/,
  'legacy sleep history must visibly warn that its old timezone mapping needs review');
assert.match(sleepModuleSource, /x\.startEpochMs<entry\.endEpochMs&&x\.endEpochMs>entry\.startEpochMs\)\)\{conflicts\+\+;/,
  'overlapping imported sessions must be reported as conflicts');
assert.match(webHtml, /Sleep\.importSessions\(sleepLogStore\(\),records\)/,
  'raw Health Connect sessions must be validated before storage');
assert.match(webHtml, /Native\.setHealthImportStatus\(message\)/,
  'Web import counts and storage errors must be reflected in Native Settings');
assert.match(nativeSettingsSource, /healthImportStatus\.setText\(healthImportSummary/,
  'Native Settings must display Health Connect import counts');
assert.match(androidShell, /public void setHealthImportStatus\(String status\)/,
  'Native bridge must accept a bounded Health Connect import summary');
assert.equal(
  fs.readFileSync('app/src/main/assets/sleep.js', 'utf8'),
  fs.readFileSync('web/sleep.js', 'utf8'),
  'Android and Web sleep modules must remain byte-identical'
);


// Manual trade lifecycle: one validation contract and explicit pending-result handling.
assert.ok(webHtml.includes('TradeRules.validate(p,cfg.risk)'), 'Native journal bridge must validate with shared TradeRules');
assert.ok(webHtml.includes('const checked=TradeRules.validate({'), 'Manual Web form must use shared TradeRules');
assert.ok(webHtml.includes('const C=TradeRules.closed(T)'), 'Daily guard must exclude pending trades from realized risk');
assert.ok(webHtml.includes('const c=TradeRules.closed(a)'), 'Performance statistics must exclude pending trades');
assert.ok(webHtml.includes("r:g(r,'result_R').trim()===''?null:nm('result_R')"), 'CSV import must preserve blank Result R as pending');
assert.ok(webHtml.includes('resultR:e.r==null?null:Number(e.r)'), 'Native Trading payload must preserve pending result as JSON null');
assert.ok(nativeTrading.includes('item.isNull("resultR")'), 'Native Trading must distinguish pending results from 0R');
assert.ok(nativeReports.includes('pendingCount'), 'Native Reports must display pending-result counts separately');
