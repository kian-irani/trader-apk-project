# Repository settings handoff

The connected GitHub actions can update source files and pull requests but do not expose repository Administration settings. These settings are optional repository-presentation actions; GitHub Pages is an informational landing page only, not a PWA or app client.

## Suggested metadata

**Description (English)**

`Persian-first native Android life & trading assistant built with Kotlin and Jetpack Compose. Offline-first planning, wellness, personal finance and a disciplined trading journal.`

**توضیح فارسی**

`دستیار بومی اندروید برای برنامه‌ریزی روزانه، پیگیری عادت‌ها و سلامت و ژورنال معاملاتی؛ ساخته‌شده با Kotlin و Jetpack Compose و با ذخیره‌سازی محلی.`

**Homepage**

`https://kian-irani.github.io/trader-apk-project/` — set only after Pages is enabled and deployment succeeds.

**Topics**

`android`, `kotlin`, `jetpack-compose`, `trading-journal`, `life-planner`, `personal-productivity`, `habit-tracker`, `offline-first`, `room-database`, `datastore`, `persian`, `farsi`, `rtl`, `risk-management`, `wellness`, `open-source`.

Do not add Flutter, React Native, MT4/MT5 integration or desktop-client topics as implemented features.

## GitHub Pages

Verified deployment evidence: workflow run [48205475148](https://github.com/kian-irani/trader-apk-project/actions/runs/48205475148) succeeded for main SHA `8342b57e420c55077088baf0f1cccffacd81d55b`, created a Pages deployment and reported environment URL `https://kian-irani.github.io/trader-apk-project/`. The web lookup in this session could not fetch the URL, so browser-level public reachability is not asserted.

Owner verification:
1. Open repository **Settings → Pages** and confirm Build and deployment uses **GitHub Actions**; do not reconfigure it if already correct.
2. Open `https://kian-irani.github.io/trader-apk-project/` in a normal browser and verify the bilingual landing page, local SVG assets and status link load.
3. Open **Settings → General → Repository homepage** and set the homepage to that URL after browser verification.
4. Keep the site informational only; it is not the Native Android app or a PWA client.

## Issues and dependency review

Keep **Issues** enabled under **Settings → General → Features**. The question form links to Discussions and Telegram. The dependency review workflow also expects GitHub dependency graph access for the public repository.

## Historical release-note cleanup

The release inventory contains four prereleases. The connector can read release metadata/assets but cannot edit release notes in this session.

Owner-only steps:

1. Open **Releases** and edit `v0.7.0-preview.1`, `v0.26.0-preview.1` and `v0.26.0-preview.2`.
2. Mark each clearly as **Legacy Hybrid/WebView/PWA preview — not the Native app**; preserve the existing assets and checksums.
3. In `v0.26.0-preview.2`, correct the body heading that currently says `0.26.0-preview.1` to `0.26.0-preview.2`.
4. Keep `v0.7.0-preview.2` labelled **Native Wellness-only unsigned Debug preview**. Do not describe it as production-signed, full-product, Play Store or device-QA verified.
5. Keep all four tags immutable; do not retag or rewrite history. `VERSION=1.0-dev` is the current development version, while these tags remain historical previews.

## Owner-only branch deletion

The integration has no branch-delete/ref-delete action. Do not use force-push or rewrite history as a workaround.

After confirming the current tip SHA and that no open PR references the branch:

1. Open the repository **Code** tab → **Branches**.
2. Search for the exact branch name.
3. Compare the displayed tip SHA with the SHA recorded in `docs/SYNC_REPORT.md`.
4. Use the branch row's **Delete** control and confirm only the exact branch.
5. Keep `main`, `chore/disable-dependabot-automation`, and the four incompatible dependency branches (#79/#85/#87/#88) intact.

Safe-to-delete candidates recorded after PR #223:
- `maintenance/branch-hygiene-automation` — `e0e4cbfa131b218d9de8ee07ea253e64d81c3cc6`; unique changes are superseded by PR #184/current main.
- `chore/phase0-repository-sync` — `395613ca72262a626d9d5619fe30a369885559de`; fully merged through PR #223.

## Workflow history audit

The integration can list workflow definitions and the latest 100 repository-wide runs, but it does not expose a reliable per-workflow `workflow_id` run-history filter in this session. Therefore a complete last-10-runs ledger for each of the 14 workflows is not asserted from partial results.

Configuration audit: all 14 workflow files now declare explicit least-privilege permissions and concurrency groups. Main CI/CodeQL/docs/Web/Pages passed on `02ddb492b5944fd80471fd7322352ee1fd568543`. The safe cleanup workflow's run `48206784999` failed on a 404 because Dependabot removed the merged setup-python branch between inventory and comparison; no deletion occurred. The follow-up branch adds a 404 skip and a validator assertion before the next cleanup run.

Owner-only verification:

1. Open the repository **Actions** tab.
2. Select each workflow from the left-hand workflow list (14 workflows in the 2026-12-09 inventory).
3. Review its latest 10 runs; record run ID, head SHA, event, conclusion and any retry/cancellation.
4. For every failure or cancellation, inspect job logs and determine whether it is a code defect, stale head, permissions issue or infrastructure failure.
5. Update `docs/SYNC_REPORT.md` with the verified run ledger and `docs/STATUS.md` with only the latest verified state.
6. Verify all workflow permissions are least-privilege, action references are pinned to reviewed major versions, concurrency groups do not cancel required checks unexpectedly, and Gradle caching is bounded.

## Discussions
1. Open **Settings → General → Features**.
2. Enable **Discussions**.
3. Create categories: Announcements, Ideas, Q&A, Show and tell, Development.
4. Pin the Roadmap & feedback post described in [DISCUSSIONS.md](DISCUSSIONS.md).

## Funding and donation settings

No `.github/FUNDING.yml` is added because the existing support method is a TRON/TRC20 wallet address, not a configured GitHub Sponsors/Open Collective provider. The address and safe-transfer instructions are shown directly in both READMEs and in `DONATE.md`.

## Social preview
The source vector is [`assets/social-preview.svg`](../assets/social-preview.svg). Run the **Export artwork PNGs** workflow from Actions and download the `Life-Trading-Assistant-Artwork-PNG` artifact; it contains `social-preview.png` at exactly 1280×640. Then upload it through **Settings → General → Social preview → Edit → Upload image → Save**. The same artifact contains banner, app icon, store graphic and preview PNGs.

## Security features and alert review

The repository has an active `.github/workflows/codeql.yml` workflow for Java/Kotlin and JavaScript/TypeScript, and `.github/dependabot.yml` still schedules weekly Gradle and GitHub Actions updates. The connected integration could not read the repository's Code Scanning Alerts, Dependabot Alerts or Pages settings endpoints; their enabled/disabled state is not asserted here.

Owner-only verification:

1. Open **Settings → Code security and analysis**.
2. Under **Dependency graph**, verify it is enabled.
3. Under **Dependabot**, enable **Dependabot alerts** and **Dependabot security updates** if available. Review security advisories separately from routine version-bump PRs.
4. Under **Code scanning**, verify the existing CodeQL workflow is enabled and current alerts are reviewed. Do not enable a second overlapping default setup without checking for duplicate analyses.
5. Under **Secret scanning**, enable secret scanning and push protection if available for this public repository.
6. Review open alerts, dismiss only with a documented reason, and rotate any credential that was ever committed. Never copy secrets into Issues, PR comments or this repository.
7. Record the enabled state and any alert disposition in a dated security review entry in `docs/STATUS.md`.

## Milestones and issue triage

The current issue inventory contains 12 open issues: #224 plus the 11 Native/UX issues listed below. Issue #222 closed automatically after PR #223; Issue #225 closed after PR #226 and successful cleanup run `48255645436`. Five dependency PRs were refreshed on current main: #228–#232; after merges #228, #229 and #231, the remaining open PRs are #232 and #233. PR #80 (`setup-python@v7`), #84 (`setup-node@v7`), #226 (404-safe cleanup), #228 (`dependency-review-action@v5`), #229 (`setup-go@v7`) and #231 (Robolectric 4.18.1) are merged. The connector can read and label issues but cannot create milestones in this session.

Owner-only steps:

1. Open **Issues → Milestones → New milestone**.
2. Create `NATIVE-10`, `NATIVE-11`, `NATIVE-12`, `NATIVE-13`, `NATIVE-14`, `NATIVE-15`, `UX` and `DOCS / PHASE 0`.
3. Assign issues using this proposed mapping (review before saving): #49/#48/#45 → `NATIVE-10`; #50/#46 → `NATIVE-11` only if their acceptance is backup/import/export, otherwise retain under Wellness/UX; #32 → `NATIVE-13`; #52/#47/#44/#31/#4 → `UX`; #224 → `DOCS / PHASE 0`. Keep `NATIVE-12`, `NATIVE-14` and `NATIVE-15` available for new acceptance issues rather than misclassifying existing ones.
4. Open each active issue and assign exactly one milestone based on its acceptance scope; do not close device-QA issues merely because CI passes.
5. Add missing area/severity/type labels where useful (for example `area:mt5`, `area:backup`, `area:ux`, `area:security`, `severity:high`, `type:qa`).
6. Link every open PR to its tracking issue and keep the issue open until its acceptance criteria are verified.

## Branch protection / ruleset for `main`

The live repository inventory on 2026-12-09 found ruleset `Allow` (`28878097`) with `enforcement=disabled` and `rules=[]`. This is not active branch protection. The connected GitHub integration cannot enable or edit repository Administration settings.

Owner-only activation steps:

1. Open `https://github.com/kian-irani/trader-apk-project/settings/rules`.
2. Select **New branch ruleset** and name it `Protect main`.
3. Set **Enforcement status** to **Active** and target the branch name pattern `main`.
4. Enable **Require a pull request before merging**. For this single-owner repository, do not require an additional approving reviewer unless a second trusted reviewer is configured; require conversation resolution if available.
5. Enable **Require status checks to pass** and add the exact check contexts after they appear on a current PR:
   - `Android Debug + Room schema`
   - `Legacy JS regression + workflow lint`
   - `Analyze java-kotlin`
   - `Analyze javascript-typescript`
   - `Documentation link check`
   - `Documentation sync guard`
   - `Dependency Review`
   - `Web PWA Validation`
   - `Export artwork PNGs`
6. Enable **Block force pushes** and **Restrict deletions** (or the equivalent ruleset toggles). Do not apply a rule that blocks the owner from emergency recovery without a documented bypass policy.
7. Save the ruleset. Re-open it and verify it is **Active**, targets only `main`, and lists the intended checks.
8. Open a small test PR and verify that merging is blocked while required checks are pending/failing and allowed only after the exact head passes. Never test by pushing directly to `main`.

The current workflow check names above come from `.github/workflows/ci.yml`, `codeql.yml` and `link-check.yml`. Check names must be selected from GitHub's live UI, not typed from memory if GitHub presents a different context string.

Linear history is optional; do not enable merge queue until it has been tested with the existing PR workflow.


## CLI
If GitHub CLI has repository-admin scope:

```bash
gh repo edit kian-irani/trader-apk-project \
  --description "Persian-first native Android life & trading assistant built with Kotlin and Jetpack Compose." \
  --add-topic android --add-topic kotlin --add-topic jetpack-compose \
  --add-topic trading-journal --add-topic life-planner --add-topic personal-productivity \
  --add-topic habit-tracker --add-topic offline-first --add-topic room-database \
  --add-topic datastore --add-topic persian --add-topic farsi --add-topic rtl \
  --add-topic risk-management --add-topic wellness --add-topic open-source
```

Set homepage only after Pages is live:

```bash
gh repo edit kian-irani/trader-apk-project --homepage https://kian-irani.github.io/trader-apk-project/
```
