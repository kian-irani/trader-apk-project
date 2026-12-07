# Repository audit — Flagship 2026 baseline

**Audit date:** 2026-12-07  
**Audited branch/head:** feat/native-10-mt5-inbox / 512c769d6f091d28b7260f90ed4d6f0cbd58a767  
**Scope:** repository instructions and Skills, Plan.md, Reading.md, product/architecture/status docs, Gradle configuration, manifest, complete app Java/Kotlin source inventory, Android tests, workflows, Room schema history and current Actions evidence.

## Executive summary

The repository has a working Native Android foundation and a green Android CI/CodeQL baseline on the audited head. It is not yet a flagship-quality finished product. The existing app should be upgraded incrementally; a rewrite would discard working planner, wellness, finance and trade logic and create unnecessary migration/build risk.

### Confirmed current foundation
- Native launcher: NativeMainActivity with Jetpack Compose.
- Legacy MainActivity/WebView remains non-exported and is not the launcher; legacy HTML/JS assets and Java bridge code remain in the APK source tree pending NATIVE-14.
- Kotlin/Compose feature screens exist for onboarding/settings, Today/Planner/Checklist, life, wellness, personal tasks/events/finance and manual trading.
- Manual dependency injection through TraderAppContainer; no Hilt/Koin.
- Room for structured local data; DataStore Preferences for app settings/reminders.
- Domain models, repository contracts and scheduling/risk helpers are present.
- Room database currently declares schema version 4 on the NATIVE-10 branch; migrations 1→2, 2→3 and 3→4 are registered.
- MT5 parser/inbox/repository foundation is present on PR #90; new Kotlin service has a distinct class name and is not registered in the manifest. Existing Java listener remains disabled by the manifest.
- No INTERNET permission; no analytics SDK, Firebase or mandatory account flow found in the app dependency list.
- Android target is compile/target SDK 36, min SDK 26 and JDK 17.

## Build and toolchain

| Area | Observed state | Gap / action |
|---|---|---|
| Gradle | Wrapper 8.14.8 with distribution SHA-256 | Keep pinned; do not upgrade incidentally |
| Android Gradle Plugin | 8.13.0 in app/build.gradle | Verify compatibility before any upgrade |
| Kotlin | 2.3.0 compiler/plugin line | Keep aligned with Compose compiler |
| Compose | Material 3 + BOM 2026.06.01 | Visual system is still minimal |
| Dependency catalog | Versions are declared in app/build.gradle | Version catalog migration is optional, separate task |
| Gradle modules | Single :app module | Establish boundaries before extraction |
| DI | Manual TraderAppContainer | Keep until a proven need for framework DI |
| CI | Android unit tests + lint + Debug APK; separate CodeQL build | Avoid duplicate heavy builds where possible; preserve PR security coverage |

## Runtime and source inventory

- Entry points: NativeMainActivity (launcher), MainActivity.java (legacy WebView, non-exported), HealthPermissionRationaleActivity.
- Platform services: legacy MtListener.java, Alarms.java, Notes.java, NativeReminderReceivers.kt. The old listener is explicitly disabled in AndroidManifest.xml.
- UI: onboarding/settings, navigation, planner, life, personal, wellness, trading and theme packages.
- Data: RoomStorage, DataStore settings/reminder repositories, Room repositories, wellness backup codec and TraderAppContainer.
- Domain: models, repository contracts, planner/reminder scheduling, trade risk and notes codecs, MT5 parser.
- Tests: domain validation, scheduler, Room/data layer, wellness backup, Compose screen/navigation tests and MT5 parser/inbox tests.
- No separate desktop source set or runnable Compose Desktop target exists.

## Data and privacy

- Room currently contains planner/status, sleep, habit/log, trade, workout/session/set, hydration, nutrition, focus, calendar, finance and MT5 inbox tables.
- Current backup codec is wellness-scoped; it is not a full application backup/restore.
- Room migrations are explicit and a v1 migration test exists, but backup/restore across every entity, corruption handling and full migration matrix remain incomplete.
- Legacy SharedPreferences queue remains in the disabled Java listener for compatibility with the legacy bridge; do not enable it. The new parser/repository stores normalized fields only.
- Notification Access remains disabled. The new Kotlin listener is deliberately not declared/activated until consent, review/edit/discard UI and revocation handling are complete.
- The parser currently accepts a narrow English ticket-prefixed order/deal shape. It does not yet support multilingual variants, confidence scoring, a broad corpus or a diagnostics UI.
- No broker credentials or order execution paths are introduced.

## UX/product gaps against Flagship 2026

| Domain | Existing foundation | Missing flagship scope |
|---|---|---|
| Onboarding | First-run Compose flow and persisted preferences | Welcome carousel, module presets, 90-second flow, trading/rhythm wizards, contextual education |
| Settings | Basic settings and permission center | Search, all sections, typed versioned schema, reset/undo and module management |
| Modules | Static navigation destinations | Runtime registry, dependency graph, data-preserving enable/disable, reorder/pin |
| Design system | Basic Material 3 dark theme, colors and typography | Light/Dark/AMOLED tokens, palettes, local fonts, UI Gallery, component catalogue |
| Localization | Persian-first hardcoded UI strings in several screens | Resource-based complete FA/EN localization, LTR/RTL and Jalali/digit preferences |
| Dashboard | Today/Planner/Checklist screens | Personalized trading/life bento dashboard, smart cards, next-session countdown |
| Trading | Manual CRUD, checklist and R metrics | Smart structured entry, auto-fill, screenshots/tags/emotions and analytics |
| Routine | Planner, reminders and scheduling helpers | Constraint solver, conflict resolution, auto-reschedule and energy-aware suggestions |
| Health/Sport/Study | Sleep import, habits, workouts, hydration, nutrition and focus | Unified modules, richer goals/progress, Health Connect extension and module lifecycle |
| Backup | Wellness JSON codec | Full backup, encrypted export, import preview, atomic rollback and MT4/MT5 statement import |
| Motion/accessibility | Standard Compose interaction | Motion system, reduced motion, TalkBack audit, color-blind palettes, >=48dp audit |
| Charts/reports | Basic trading metrics | Custom Canvas equity/heatmap/session charts, weekly/monthly reports and export |
| Desktop/widgets | No runnable desktop target or Glance widgets found | Defer until Android core is stable; do not advertise as shipped |

## Room schema snapshot finding

The checked-in branch tree contains only Room schema snapshots 1.json and 2.json. The successful main CI artifact for run 47815404603 contains generated 3.json; the successful NATIVE-10 CI artifact for run 47842825778 contains generated 4.json. Thus the current source can build and generate v4, but the committed schema history is incomplete.

**Required follow-up:** commit the generated v3 and v4 snapshots from the Room compiler artifacts and strengthen validate-room-schemas.py to assert that the committed highest schema version equals TraderDatabase.SCHEMA_VERSION. Never hand-edit entity definitions in generated schema JSON.

## Verified CI baseline on audited head

- Head SHA: 512c769d6f091d28b7260f90ed4d6f0cbd58a767.
- Android CI run 47842825778: PASS.
- CodeQL run 47842825768: PASS.
- Legacy JS/workflow lint job: PASS.
- Documentation link check, artwork export and dependency review: PASS.
- Unit tests: 85 tests across 18 suites; 0 failures, 0 errors, 0 skipped.
- Android lint: 0 errors, 9 warnings, 4 hints. Remaining warnings include primitive Compose state boxing and launcher icon shape/location.
- Debug APK artifact: 15,656,061 bytes (about 14.9 MiB). Artifact is a CI Debug build, not a production release.
- No physical-device QA, Play Store validation, desktop runtime or production signing is claimed.

## Root-cause incident

Run 47841126515 failed at compileDebugJavaWithJavac because MtListener.java was removed while MainActivity.java and Alarms.java still called MtListener.prefs(Context). The four exact call sites and preventive correction are recorded in docs/CI_FAILURE_ANALYSIS.md. The correction restores the Java compatibility class, renames the new Kotlin service and adds a CI compatibility preflight.

## Priority order from this audit

1. Complete and commit Room schema history v3/v4; enforce schema-version parity.
2. Finish NATIVE-10 review/edit/discard and consent/revocation lifecycle before activation.
3. Stabilize Phase 0 build/CI/compatibility gates and clean lint warnings.
4. Build design tokens/components/UI Gallery before visual feature expansion.
5. Implement searchable Settings and real runtime Module Registry.
6. Rework onboarding/dashboard/journal and complete full backup/restore.
7. Add remaining smart engines, import, reports, accessibility/performance and adaptive integrations.
8. Only then complete WebView retirement and Native release candidate.

## Audit limitations

This audit is source/repository/CI based. It does not claim emulator visual inspection, physical Samsung device testing, battery/Doze behavior verification, screenshot comparison, cold-start profiling or desktop validation. These remain explicit acceptance tasks.
