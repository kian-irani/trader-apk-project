# Project status

**Last verified:** 2026-12-07  
**Canonical integration branch:** `main`  
**Verified main SHA:** `e9f658b4bf8c9f2ad73ddcaa8f381bba480c47a9`  
**Active work branch:** `ux/ux-00-audit-foundations`  
**Active PR:** [#91 — UX-00 audit and foundations](https://github.com/kian-irani/trader-apk-project/pull/91)

## Current reality

- Native milestones **NATIVE-01 through NATIVE-09 are integrated** into `main`.
- NATIVE-09 was merged through [PR #75](https://github.com/kian-irani/trader-apk-project/pull/75).
- Post-merge CI run **47815404603** completed successfully; Android/Room and legacy JS/workflow validation passed.
- Post-merge CodeQL run **47815404631** completed successfully; Java/Kotlin and JavaScript/TypeScript analyses passed.
- Native app scope now includes onboarding/settings, Today/Planner/Checklist, sleep/habits/reminders, workouts/hydration/optional nutrition/study-focus, personal tasks/events/finance and the first Native trading journal/risk-planning foundation.
- NATIVE-09 adds manual trade CRUD, a persistent trading checklist and R-multiple metrics. Directional risk-level validation is present; monetary position sizing remains disabled until valid account balance and instrument contract metadata are explicitly provided.
- NATIVE-10 MT5 notification ingestion is in progress on open PR #90 (`5edeca8e4df5f39696648fe4c474c417e6232273`); CI, CodeQL, Dependency Review and link-check passed on that PR head. The listener remains disabled. The existing listener must remain fail-closed until opt-in consent, parser validation, durable queueing, deduplication and review/edit/delete flow are complete.
- NATIVE-11 unified backup/restore is not complete. The current wellness backup codec is limited to wellness records.
- NATIVE-12 analytics/reports, NATIVE-13 security/accessibility/performance/device QA, NATIVE-14 WebView retirement and NATIVE-15 Native RC remain open.
- No Native public preview has been published. Historical Releases contain legacy Hybrid/WebView previews only.
- No production-signed APK, Play Store release or physical-device QA is claimed.

## Milestones

| Milestone | Status | Evidence / boundary |
|---|---|---|
| NATIVE-01 — audit and architecture decision | DONE | ADR-0001 approved |
| NATIVE-02 — Native shell and toolchain | DONE | Compose foundation and Android build |
| NATIVE-03 — onboarding/settings/permissions | DONE | DataStore settings and permission rationale/status |
| NATIVE-04 — domain/data foundation | DONE | Room/DataStore foundations and schema validation |
| NATIVE-05 — Today/Planner/Calendar/Checklist | DONE | PR #68 merged |
| NATIVE-06 — sleep/habits/reminders | DONE | PR #69 merged; Health Connect sleep import is read-only and opt-in |
| NATIVE-07 — fitness/wellness/study-focus | DONE | PR #73 implementation integrated; Room v2 and wellness backup codec |
| NATIVE-08 — tasks/events/personal finance | DONE | PR #74 merged |
| NATIVE-09 — trading journal/risk/checklist | DONE | PR #75 merged; main SHA above; post-merge CI and CodeQL passed |
| NATIVE-10 — MT5 read-only notification pipeline | IN PROGRESS | Open PR #90; checks passed on PR head, not merged to main |
| NATIVE-11 — unified backup/restore | OPEN | All app domains, versioning and restore safety |
| NATIVE-12 — analytics and reports | OPEN | Life/trading/behavior summaries and validated calculations |
| NATIVE-13 — security/accessibility/performance/QA | OPEN | Device and automated QA, privacy and usability |
| NATIVE-14 — WebView retirement | OPEN | Remove legacy runtime only after Native parity |
| NATIVE-15 — Native RC | OPEN | Release gates and verified preview artifact |

## CI evidence on current main

| Workflow | Run | Result |
|---|---:|---|
| CI | [47815404603](https://github.com/kian-irani/trader-apk-project/actions/runs/47815404603) | PASS |
| CodeQL Security Analysis | [47815404631](https://github.com/kian-irani/trader-apk-project/actions/runs/47815404631) | PASS |

These results apply to the verified main SHA listed above. They do not establish physical-device behavior or production signing.

## Product and safety decisions

- `main` is the only integration and release branch; use short-lived topic branches and PRs.
- Native architecture is Kotlin-first, Jetpack Compose, Room and DataStore.
- Local-first/offline-first; no backend, account service or cloud sync in the current MVP.
- Health Connect sleep reads are read-only and consent-based.
- MT5 is read-only and opt-in; no broker credentials and no order/position execution.
- Monetary risk and position sizing stay disabled until required user/account/instrument metadata exists.
- Reminders are local; a reminder is not proof of completion.
- Room schema JSON is generated output and must never be hand-edited.
- Production signing requires protected secrets and a separate controlled release process.
- Legacy WebView remains only until NATIVE-14; no new feature work belongs there.

## Needs-User / external gates

- Enable main branch protection/ruleset requiring the relevant PR CI checks. The current GitHub connector cannot change repository Administration settings.
- Install a future Native Debug Preview on the physical Samsung Galaxy A53 and verify RTL, font scaling, persistence, Health Connect consent/revocation, alarms/notifications, Doze, reboot, timezone, accessibility and performance.
- Configure a public privacy policy URL in Play Console before any production Health Connect release.
- Add release-signing secrets only when a signed production release is intentionally prepared.
- Bundle Vazirmatn + Inter locally with SIL OFL license texts; owner approval is resolved by the 2026-12-07 master brief.

## Open pull requests / operations

- PR #75 — NATIVE-09 — merged.
- PR #90 — NATIVE-10 MT5 parser and Room inbox foundation — open; listener remains disabled and consent/privacy gates are incomplete.
- PR #91 — UX-00 audit, launcher theme and repository documentation cleanup — open; do not merge until all exact-head checks pass.
- Repository Description, Homepage, Topics and Social Preview cannot be changed through the currently exposed GitHub actions. Prepared exact metadata and the 1280×640 source artwork are in [REPOSITORY_PROFILE.md](REPOSITORY_PROFILE.md) and [social-preview.svg](brand/social-preview.svg); an owner must upload the rendered image and apply the metadata in repository settings.

## Next step

Continue UX-00 on `ux/ux-00-audit-foundations`: fix the API-26 lint failure found on the initial PR #91 head (`android:windowLightNavigationBar` was declared in unqualified resources although it requires API 27), complete the root/documentation cleanup, then re-run exact-head CI. Keep PR #90 open and the MT5 listener disabled until UX and consent/privacy gates are satisfied. Do not add broker credentials, network access or order execution.


## UX redesign workstream — 2026-12-07

- UX-00…UX-07 are scheduled ahead of NATIVE-10…15 by explicit owner direction; NATIVE acceptance criteria remain unchanged.
- UX-00 audit is in `docs/AUDIT_UX.md`. Source audit confirms legacy window theme, duplicate boot receivers, missing local fonts, wellness-only backup, and form-like onboarding/settings.
- This checkpoint changes launcher theme to SplashScreen + Material 3 DayNight, enables edge-to-edge on NativeMainActivity and localizes the launcher label. Font binaries, screenshot rendering, HardcodedText lint and visual QA remain open.
- PR #90 is the active NATIVE-10 implementation branch; CI and CodeQL passed on its exact head, but it is not merged.

## Repository launch presence — working branch

- The bilingual READMEs now expose the donation address directly in both languages: TRON network, TRC20 standard, plus transfer-safety guidance and a link to the full `DONATE.md`.
- The README visual system now uses the new brand banners, diagrams, feature cards and clearly labelled vector UI previews. They are illustrative source-derived assets, not device screenshots.
- `docs-site/` contains the bilingual interactive landing page, privacy and terms pages, sitemap and favicon. The Pages workflow stages shared artwork before deployment.
- New guides cover install, user workflows, MetaTrader's currently disabled status, build commands, localization, screenshots and repository settings.
- New governance files include MIT license, version marker, Code of Conduct, root contribution guide, privacy statement, issue question form, Dependabot, CODEOWNERS and labeler configuration.
- Release automation publishes a debug-signed test APK with SHA256SUMS only for version tags; it is not a production-signed release.
- The documentation link-check workflow validates canonical launch documents. Browser rendering, Lighthouse, real device screenshots, GitHub Pages activation and GitHub repository metadata are still unverified/owner actions.
- Working branch: `docs/polish-overhaul`. Do not treat this branch as merged or the landing page as live until PR checks, merge and Pages deployment are verified.


## UX and repository governance checkpoint — 2026-12-07

- UX-00…UX-07 are sequenced ahead of NATIVE-10…15. Existing NATIVE definitions and acceptance criteria remain unchanged.
- PR #91 is the active UX-00 PR. Its initial exact-head CI had one real failure: Android Lint rejected `android:windowLightNavigationBar` in unqualified resources because the attribute requires API 27 while minSdk is 26. The targeted correction is to put this attribute in API-27-qualified resources; no suppression is accepted.
- Initial PR head passed Render, Local Links, Legacy JS/Workflow Lint, Dependency Review and both CodeQL analyses. Android Debug + Room schema failed at `:app:lintDebug`; do not call the PR green.
- Root cleanup policy: only build/runtime-required files, GitHub configuration, primary bilingual README, standard legal/community files and the root AGENTS entry point remain at repository root. Planning, agent policy, reading guide, legacy APK instructions and donation details move under docs/.
- `workflow-copy.txt` was an obsolete duplicate workflow using a separate Gradle install and release-signing secrets; it is removed. Active workflows remain only in `.github/workflows/`.
- `docs/STATUS.md` is the single source of truth; `docs/PLAN.md` is the execution checklist; `docs/MASTER_ROADMAP.md` is the scope/milestone roadmap. Historical snapshots are explicitly labelled archives.
- No public Native preview, physical-device QA, production signing or final visual QA is claimed.

## Next step

1. Confirm the API-27 resource overlay fix and documentation/root cleanup on the latest PR #91 head.
2. Require Android Debug + Room schema, Legacy JS/Workflow Lint, Render, Local Links, Dependency Review and CodeQL to pass on that exact head.
3. Merge only after all required checks pass; then verify post-merge CI on `main`.
4. Complete remaining UX-00 work (local fonts/licenses, screenshot renderer and lint/static-analysis guardrails) before UX-01.
