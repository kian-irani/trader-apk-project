# Project status

**Last verified:** 2026-12-07  
**Canonical integration branch:** `main`  
**Last verified main SHA:** `a4d98aa24d92b9c161899fbe97a605711dfce32f`  
**Active documentation branch:** `docs/ux00-post-merge-sync`  
**Active PR:** post-merge status/plan/roadmap synchronization for UX-00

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
| UX-00 | PARTIAL — PR #91 merged | Source audit, native window/splash foundation, localized label, root cleanup and documentation authority are integrated. Fonts/licenses, screenshot baselines, HardcodedText lint, static-analysis/architecture gates and visual QA remain open. |
| UX-01 | NEXT | Semantic Light/Dark/AMOLED design system, typography, formatters, shared components, motion and UI Gallery |
| UX-02 | OPEN | Module registry, dependency handling, typed settings registry and native searchable Settings |
| UX-03 | OPEN | Splash, skippable onboarding, permissions center and fail-closed MT helper |
| UX-04 | OPEN | Module-generated navigation and bento dashboard |
| UX-05 | OPEN | Trade entry, Journal and Analytics UI |
| UX-06 | OPEN | 24-hour Planner and lifestyle modules |
| UX-07 | OPEN | Accessibility, RTL, performance, motion and rendered visual QA |

## UX-00 merged scope and validation

PR [#91](https://github.com/kian-irani/trader-apk-project/pull/91) was squash-merged into `main` as `a4d98aa24d92b9c161899fbe97a605711dfce32f`.

Integrated:
- Source-based Native UX audit (P1–P16).
- AndroidX SplashScreen + Material 3 DayNight window theme, edge-to-edge setup and localized launcher label.
- API-26-safe system-bar appearance using WindowCompat; no lint suppression or minSdk increase.
- Root documentation cleanup and canonical docs taxonomy.
- Bilingual README/FAQ/link updates and documentation link-check workflow paths.

Exact PR-head validation on commit `2a360037256fa4b56e0527c5b60f30809894719c`:
- Android Debug + Room schema: PASS; unit tests, lint and Debug APK steps succeeded.
- Legacy JS regression + workflow lint: PASS.
- Documentation local-link check: PASS.
- Artwork export: PASS.
- Dependency Review: PASS.
- CodeQL Java/Kotlin and JavaScript/TypeScript: PASS.
- PR reviews and blocking review threads: none.

Post-merge validation on `main` commit `a4d98aa24d92b9c161899fbe97a605711dfce32f`:
- Documentation link check run [47853723425](https://github.com/kian-irani/trader-apk-project/actions/runs/47853723425): PASS.
- Android CI run [47853723500](https://github.com/kian-irani/trader-apk-project/actions/runs/47853723500): IN PROGRESS at last check.
- CodeQL run [47853723484](https://github.com/kian-irani/trader-apk-project/actions/runs/47853723484): IN PROGRESS at last check.

Do not infer post-merge Android/CodeQL success from PR-head success. Refresh exact main runs before declaring the integration fully verified.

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
- Bundle Vazirmatn and Inter with SIL OFL licenses and in-app attribution.
- Generate truthful Compose screenshot renders; do not label vector concepts as screenshots.

## Needs-User

- Enable a `main` branch ruleset requiring pull requests and stable CI checks; the connected GitHub integration cannot change repository Administration settings.
- Install a future Native Debug build on the Samsung Galaxy A53 and perform physical-device QA: RTL, font scaling, persistence, Health Connect consent/revocation, alarms, Doze, reboot, timezone, accessibility and performance.
- Apply repository Description, Topics, social preview upload and Pages source/deployment settings; see `docs/REPOSITORY_PROFILE.md`.
- Add production signing secrets only when a production-signed release is intentionally prepared.
- Configure a public privacy policy URL before any production Health Connect release.

## Next actions

1. Refresh post-merge Android CI and CodeQL runs for main SHA `a4d98aa24d92b9c161899fbe97a605711dfce32f`; inspect any failing job/step/log before changing code.
2. Finish UX-00: bundle licensed Vazirmatn/Inter fonts, add Compose screenshot renderer/baselines, add HardcodedText lint and static-analysis/architecture gates.
3. Start UX-01 only after UX-00 foundation acceptance criteria are met.
4. Keep PR #90 and the MT5 notification listener fail-closed until UX and privacy gates are satisfied.
