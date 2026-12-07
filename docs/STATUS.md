# Project status

**Last verified:** 2026-12-07  
**Canonical integration branch:** `main`  
**Verified main SHA:** `e9f658b4bf8c9f2ad73ddcaa8f381bba480c47a9`  
**Active work branch:** `ux/ux-00-audit-foundations`  
**Active PR:** [#91 — UX-00 audit, repository cleanup and theme foundations](https://github.com/kian-irani/trader-apk-project/pull/91)

> This is the single source of truth for current implementation status. Historical plans, archived audits and old handoffs never override this file, the current source, tests or exact-head GitHub Actions.

## Product state

- Product: **Life & Trading Assistant** — Persian-first Native Android application.
- Stack: Kotlin, Jetpack Compose, Room, DataStore, Android SDK 36, min SDK 26, JDK 17, Gradle Wrapper 8.14.8.
- Product constraints: local/offline-first; no INTERNET permission, accounts, tracking, analytics or cloud SDKs.
- MT5 is read-only and opt-in. No broker credentials and no order placement, modification or closing.
- Monetary position sizing remains disabled until valid account and instrument contract metadata exist.
- No Native public preview, production-signed APK, Play Store release or physical-device QA is claimed.

## Native milestones

| Milestone | Status | Evidence / boundary |
|---|---|---|
| NATIVE-01…09 | DONE / integrated | NATIVE-09 merged through PR #75; main CI and CodeQL passed on the verified main SHA |
| NATIVE-10 | IN PROGRESS — PR #90 | Parser and Room inbox foundation under review; listener remains disabled until consent/privacy gates pass |
| NATIVE-11 | OPEN | Unified versioned backup/restore across every Room table and DataStore |
| NATIVE-12 | OPEN | Validated analytics and reports |
| NATIVE-13 | OPEN | Security, accessibility, performance and device QA |
| NATIVE-14 | OPEN | Retire WebView/runtime only after Native parity |
| NATIVE-15 | OPEN | Native RC and verified release process |

## UX redesign milestones

By owner direction, UX-00…UX-07 are sequenced before NATIVE-10…15. Existing NATIVE definitions and acceptance criteria remain unchanged.

| Milestone | Status | Scope |
|---|---|---|
| UX-00 | IN PROGRESS — PR #91 | Source audit, native window/splash foundation, root cleanup and documentation authority |
| UX-01 | OPEN | Semantic Light/Dark/AMOLED design system, typography, formatters, shared components, motion and UI Gallery |
| UX-02 | OPEN | Module registry, dependency handling, typed settings registry and native searchable Settings |
| UX-03 | OPEN | Splash, onboarding, permissions center and fail-closed MT helper |
| UX-04 | OPEN | Module-generated navigation and bento dashboard |
| UX-05 | OPEN | Trade entry, Journal and Analytics UI |
| UX-06 | OPEN | 24-hour Planner and lifestyle modules |
| UX-07 | OPEN | Accessibility, RTL, performance, motion and rendered visual QA |

## Active PR #91 — exact validation boundary

The first PR head exposed a real Android Lint failure: `android:windowLightNavigationBar` requires API 27 but had been declared in base resources while minSdk is 26. It has been removed from the XML theme and system-bar appearance is now configured through `WindowCompat.getInsetsController`.

The first repository-cleanup link-check also exposed references to the deleted root docs. README links, FAQ, docs index and the link-check input list were corrected in follow-up commits.

**Do not merge PR #91 until fresh checks pass on its latest head.** The previous failures belong to earlier PR heads and must not be mistaken for the final result.

Required exact-head checks:
- Android Debug + Room schema (unit tests, lint, Debug APK)
- Legacy JS regression + workflow lint
- Documentation local-link check
- Render/artwork export
- Dependency Review
- CodeQL Java/Kotlin and JavaScript/TypeScript

## Repository documentation policy

- `docs/STATUS.md`: only current status source.
- `docs/PLAN.md`: detailed execution checklist and acceptance criteria.
- `docs/MASTER_ROADMAP.md`: product scope, milestones and sequencing.
- `docs/DECISIONS.md`: durable architecture and product decisions.
- `docs/STRUCTURE.md`: root allowlist and documentation taxonomy.
- Root-level project instructions and long-form planning are not permitted; keep only the platform-required root files listed in STRUCTURE.md.
- The unused `workflow-copy.txt` was removed. Active GitHub workflows live only in `.github/workflows/`.
- `docs/PROJECT_STATUS.md` is a compatibility pointer to this file, not a second status document.

## Safety and data gates before any public Native preview

- Remove duplicate boot-rescheduling ownership and prove reminder scheduling idempotent.
- Verify exact-alarm permission and visible WorkManager/inexact fallback behavior.
- Deliver unified, versioned, checksummed backup/restore for all Room tables and DataStore, with dry-run preview and migration tests.
- Keep MT5 listener disabled until consent, redaction, retention, deduplication and review/delete controls are complete.
- Preserve all Room data with tested migrations; never hand-edit generated schema JSON.
- Bundle Vazirmatn and Inter with SIL OFL licenses and in-app attribution.
- Generate truthful Compose screenshot renders; do not label vector concepts as screenshots.

## Needs-User

- Enable a `main` branch ruleset requiring pull requests and stable CI checks; the connected GitHub integration cannot change repository Administration settings.
- Install a future Native Debug build on the Samsung Galaxy A53 and perform the physical-device checklist: RTL, font scaling, persistence, Health Connect consent/revocation, alarms, Doze, reboot, timezone, accessibility and performance.
- Apply repository Description, Topics, social preview upload and Pages source/deployment settings; see [REPOSITORY_PROFILE.md](REPOSITORY_PROFILE.md).
- Add production signing secrets only when a production-signed release is intentionally prepared.
- Configure a public privacy policy URL before any production Health Connect release.

## Main-branch CI evidence

| Workflow | Run | Result |
|---|---:|---|
| CI | [47815404603](https://github.com/kian-irani/trader-apk-project/actions/runs/47815404603) | PASS |
| CodeQL | [47815404631](https://github.com/kian-irani/trader-apk-project/actions/runs/47815404631) | PASS |

These runs apply only to main SHA `e9f658b4bf8c9f2ad73ddcaa8f381bba480c47a9`; they do not prove the latest PR build or physical-device behavior.

## Next action

The documentation local-link check passed after the root-path corrections. Verify Android Debug + Room schema, Legacy JS/workflow lint, Render, Dependency Review and both CodeQL analyses on the latest PR #91 head; merge only after all exact-head checks pass, then verify post-merge CI on `main`. Continue UX-00 font/license, screenshot-rendering and lint/static-analysis work before UX-01. Keep PR #90 and the MT5 listener fail-closed until UX and privacy gates are satisfied.
