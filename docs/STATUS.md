# Project status

**Last verified:** 2026-12-07  
**Canonical integration branch:** `main`  
**Last verified main SHA:** `66f7c1ea59064052f0c4e8f3078fd56642788319`  
**Active implementation branch:** `ux/ux-00-font-assets-next`  
**Active PR:** [#93 — bundle licensed Vazirmatn and Inter fonts](https://github.com/kian-irani/trader-apk-project/pull/93)

> This is the single source of truth for current implementation status. Source, tests and exact-head GitHub Actions are the evidence; older handoffs are historical.

## Product state

- Product: **Life & Trading Assistant**, Persian-first Native Android.
- Stack: Kotlin, Jetpack Compose, Room, DataStore, Android SDK 36, min SDK 26, JDK 17, Gradle Wrapper 8.14.8.
- Local/offline-first; no INTERNET permission, accounts, tracking, analytics or cloud SDKs.
- MT5 is read-only and opt-in. No broker credentials and no order placement, modification or closing.
- Monetary position sizing remains disabled until valid account and instrument contract metadata exist.
- No Native public preview, production-signed APK, Play Store release or physical-device QA is claimed.

## Native milestones

| Milestone | Status | Evidence / boundary |
|---|---|---|
| NATIVE-01…09 | DONE / integrated | NATIVE-09 merged through PR #75 |
| NATIVE-10 | IN PROGRESS — draft PR #90 | Parser and Room inbox foundation; listener remains disabled until consent, review/edit/discard and privacy gates pass |
| NATIVE-11 | OPEN | Unified versioned backup/restore across every Room table and DataStore |
| NATIVE-12 | OPEN | Validated analytics and reports |
| NATIVE-13 | OPEN | Security, accessibility, performance and device QA |
| NATIVE-14 | OPEN | Retire WebView/runtime only after Native parity |
| NATIVE-15 | OPEN | Native RC and verified release process |

## UX redesign milestones

UX-00…UX-07 are sequenced before NATIVE-10…15. Existing NATIVE definitions and acceptance criteria remain unchanged.

| Milestone | Status | Scope |
|---|---|---|
| UX-00 | IN PROGRESS — PR #93 | PR #91 audit/theme/root cleanup merged; PR #92 status/plan/roadmap synchronization merged; PR #93 bundles licensed Vazirmatn/Inter and applies Vazirmatn weights. Screenshot baselines, HardcodedText lint, static-analysis/architecture gates and visual QA remain open. |
| UX-01 | NEXT | Semantic Light/Dark/AMOLED design system, typography, formatters, shared components, motion and UI Gallery |
| UX-02 | OPEN | Module registry, dependency handling, typed settings registry and native searchable Settings |
| UX-03 | OPEN | Splash, skippable onboarding, permissions center and fail-closed MT helper |
| UX-04 | OPEN | Module-generated navigation and bento dashboard |
| UX-05 | OPEN | Trade entry, Journal and Analytics UI |
| UX-06 | OPEN | 24-hour Planner and lifestyle modules |
| UX-07 | OPEN | Accessibility, RTL, performance, motion and rendered visual QA |

## Merged UX-00 scope

- PR [#91](https://github.com/kian-irani/trader-apk-project/pull/91), squash merge `a4d98aa24d92b9c161899fbe97a605711dfce32f`: source audit P1–P16, AndroidX SplashScreen + Material 3 DayNight, localized launcher label, API-26-safe system bars, edge-to-edge and root/docs cleanup.
- PR [#92](https://github.com/kian-irani/trader-apk-project/pull/92), squash merge `66f7c1ea59064052f0c4e8f3078fd56642788319`: synchronized STATUS, PLAN and MASTER_ROADMAP with actual merged state and validation evidence.

## Current PR #93 — font assets

- Branch: `ux/ux-00-font-assets-next`; head `5742316940cdf07681bbbb9a23367f78a76724dd`.
- Adds Vazirmatn Regular, Medium, SemiBold and Bold local Android font resources.
- Adds Inter Variable local font resource for explicit Latin/numeric typography.
- Applies Vazirmatn weights to the existing Compose typography.
- Includes full SIL Open Font License texts and `docs/FONTS.md`.
- Displays Vazirmatn/Inter and SIL OFL 1.1 attribution in the Settings screen.
- No runtime network fetch, remote font provider, new permission or Room schema change.
- PR checks for the latest head are pending; do not mark the font task complete until exact-head CI and CodeQL pass and the PR is merged.

## Validation evidence

PR #91 exact-head checks passed: Android Debug + Room schema, legacy JS/workflow lint, documentation links, artwork export, Dependency Review and both CodeQL analyses.

Post-merge `main` validation:
- PR #91 merge SHA `a4d98aa24d92b9c161899fbe97a605711dfce32f`: Android CI, CodeQL and documentation link check all passed.
- PR #92 merge SHA `66f7c1ea59064052f0c4e8f3078fd56642788319`: Android CI run [47857362835](https://github.com/kian-irani/trader-apk-project/actions/runs/47857362835), CodeQL run [47857362839](https://github.com/kian-irani/trader-apk-project/actions/runs/47857362839) and documentation link check run [47857362986](https://github.com/kian-irani/trader-apk-project/actions/runs/47857362986) all passed.

## Remaining UX-00 acceptance

- Bundle Vazirmatn/Inter binaries and full OFL licenses — PR #93, pending exact-head validation and merge.
- Add Compose screenshot-test infrastructure and genuine rendered baseline images.
- Add HardcodedText lint error and static-analysis/architecture gates.
- Complete visual QA for RTL, font scaling, system bars, dark/light modes and edge cases.

## Repository documentation policy

- `docs/STATUS.md`: only current status source.
- `docs/PLAN.md`: detailed execution checklist and acceptance criteria.
- `docs/MASTER_ROADMAP.md`: product scope, milestones and sequencing.
- `docs/DECISIONS.md`: durable architecture and product decisions.
- `docs/STRUCTURE.md`: root allowlist and documentation taxonomy.
- Long-form plans, policies, guides and release records belong under `docs/`; active workflows belong only in `.github/workflows/`.
- `docs/PROJECT_STATUS.md` is a compatibility pointer, not a second status source.

## Safety and preview gates

- Remove duplicate boot-rescheduling ownership and prove reminder scheduling idempotent.
- Verify exact-alarm permission and visible WorkManager/inexact fallback behavior.
- Deliver unified, versioned, checksummed backup/restore for all Room tables and DataStore, with dry-run preview and migration tests.
- Keep MT5 listener disabled until consent, redaction, retention, deduplication and review/delete controls are complete.
- Preserve all Room data with tested migrations; never hand-edit generated schema JSON.
- Keep font binaries and their OFL texts together with in-app attribution.
- Generate truthful Compose screenshot renders; do not label vector concepts as screenshots.

## Needs-User

- Enable a `main` branch ruleset requiring pull requests and stable CI checks; the connected GitHub integration cannot change repository Administration settings.
- Install a future Native Debug build on the Samsung Galaxy A53 and perform physical-device QA: RTL, font scaling, persistence, Health Connect consent/revocation, alarms, Doze, reboot, timezone, accessibility and performance.
- Apply repository Description, Topics, social preview upload and Pages source/deployment settings; see `docs/REPOSITORY_PROFILE.md`.
- Add production signing secrets only when a production-signed release is intentionally prepared.
- Configure a public privacy policy URL before any production Health Connect release.

## Next actions

1. Validate PR #93 on its exact head: Android unit tests, lint, Debug APK, unchanged Room schema, docs links and CodeQL.
2. Merge PR #93 only after all required checks pass.
3. Add Compose screenshot renderer and real baselines.
4. Add HardcodedText lint and static-analysis/architecture gates.
5. Start UX-01 only after UX-00 foundation acceptance criteria are met.
6. Keep PR #90 and the MT5 notification listener fail-closed until consent and privacy gates pass.
