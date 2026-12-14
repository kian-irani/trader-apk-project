# Repository settings handoff

**Status:** GitHub Administration changes are outside the connected agent's available permissions. The settings below are recommendations, not claims that the live configuration has been changed or verified.

The repository has one branch: `main`. The owner deleted every other branch on 2026-12-15. All product work is committed directly to `main`; no topic branches, tags, Pull Requests or draft Pull Requests are part of the development workflow, and the agent never recreates them.

## Canonical repository metadata

**Description (English)**

`Persian-first native Android life & trading assistant built with Kotlin and Jetpack Compose. Offline-first planning, wellness, personal finance and a disciplined trading journal.`

**توضیح فارسی**

`دستیار بومی اندروید برای برنامه‌ریزی روزانه، پیگیری عادت‌ها و سلامت و ژورنال معاملاتی؛ ساخته‌شده با Kotlin و Jetpack Compose و با ذخیره‌سازی محلی.`

**Homepage**

`https://kian-irani.github.io/trader-apk-project/`

Use the homepage only after the current Pages deployment and public landing page have been verified in a browser. The Pages site is informational only; it is not the app runtime, WebView client or PWA.

**Topics**

`android`, `kotlin`, `jetpack-compose`, `trading-journal`, `life-planner`, `personal-productivity`, `habit-tracker`, `offline-first`, `room-database`, `datastore`, `persian`, `farsi`, `rtl`, `risk-management`, `wellness`, `open-source`.

Do not label unimplemented platforms or capabilities as shipped (including Flutter, React Native, desktop clients or broker order execution).

## Ruleset required for main

**Live observation:** ruleset `Allow` (ID `28878097`) is present but has `enforcement=disabled` and an empty `rules` array. The connected integration's request to read branch protection for `main` returned HTTP 403 `Resource not accessible by integration`. No active protection is asserted.

The intended ruleset must target only `main` and be Active. Configure it to:

1. Block force pushes.
2. Restrict branch deletion.
3. Require the stable Fast Gate check `Android Debug + Room schema`.
4. **Do not require a pull request**, review, merge queue or squash merge. Direct commits to `main` are the documented delivery model.
5. Permit the `github-actions[bot]` identity to push generated Room schema snapshots. Use the narrowest GitHub Actions bypass available for the recorder; do not broaden bypass to unrelated actors or users.
6. Do not require path-filtered, scheduled, manual, Heavy, release or presentation workflows as ordinary Fast Gate checks.

These settings are not applied by this agent. The repository owner must update GitHub **Settings → Rules → Rulesets**, then inspect the resulting active ruleset. A disabled ruleset with no rules does not protect `main`.

## Room snapshot automation

`.github/workflows/room-schema-autorecord.yml` is the main-only Room snapshot recorder. After a Room source/schema push to `main`, it runs KSP, validates continuous committed snapshots, and commits generated JSON as `github-actions[bot]`. The next non-bot commit verifies the snapshot history with `Android Debug + Room schema` on that exact SHA; a bot push made with `GITHUB_TOKEN` does not trigger a new CI run.

`.github/workflows/room-schema-record.yml` is retired and manual-only. Never hand-edit `app/schemas/*.json`.

## Branch cleanup (retired in practice)

All non-`main` branches were deleted by the owner on 2026-12-15, so there is nothing left to clean up. `.github/workflows/delete-merged-topic-branch.yml` remains only as a harmless safety net: it runs on pushes to `main`, preserves `main`, protected refs and open Pull Request heads, and reads the manifest `docs/archive/branch-cleanup-candidates.txt`, which is now intentionally empty (comments only). Do not add names to the manifest, do not run the retired legacy cleanup scripts, do not create archive tags, and do not hand-delete refs. Old `archive/*` tags, if present, are historical and are not touched by the agent.

Recovering old work: read the commit by SHA (or its Pull Request head reference) and port the content onto `main` as small commits. Never recreate a branch.

## GitHub Pages and social preview

The optional bilingual landing page is maintained separately from the Native Android app. The vector social-preview source is `assets/social-preview.svg`; GitHub's social-preview upload setting is separate and is not considered configured merely because the source file exists.

## Dependabot (disabled by the owner)

Dependency-update automation is turned off on purpose (decision D15). Dependency and toolchain changes are explicit PLAN tasks verified by exact-SHA CI. To keep it disabled, the owner does these once in GitHub (no agent action is needed):

1. **Version updates:** delete the file `.github/dependabot.yml` (open it in the GitHub web UI, use the three-dot menu, Delete file, commit directly to `main`). Without this file Dependabot opens no version-update Pull Requests.
2. **Security updates:** repository **Settings → Advanced Security** (under "Security and quality"): next to "Dependabot security updates" click **Disable**.
3. **Alerts (optional):** in the same page, next to "Dependabot alerts" click **Disable** if alert emails and automatic security PRs are not wanted. This also stops security updates, which depend on alerts.
4. Close any leftover `dependabot/*` Pull Requests and delete leftover `dependabot/*` branches by hand. If a `dependabot/*` branch ever reappears, the agent ignores it.

The agent does not verify these settings. Until the owner confirms them, treat them as unverified. The `dependency-review.yml` workflow is a separate check and is not part of Dependabot.

## Security and administration state

The repository contains CodeQL and dependency-review workflow files, but their live alert, dependency-graph, push-protection and administration state is not verified by the available integration. Do not claim that a security feature is enabled solely because a workflow or config file exists.

Any changes under GitHub Settings, including rulesets, Pages, social preview, security configuration, repository metadata and release administration, must be reported as unverified until the live setting is checked. No credentials or secrets belong in the repository.
