# UX audit — Native baseline

**Audit date:** 2026-12-07  
**Audited ref:** `main` at `e9f658b4bf8c9f2ad73ddcaa8f381bba480c47a9`  
**Scope:** repository source, manifest, Compose navigation/screens, Gradle configuration, Room backup implementation, workflows and current GitHub metadata. This is a source audit, not device QA.

## Executive finding

The preview's weak visual quality is caused by foundational gaps rather than a single bad screen: the window still starts with a legacy platform theme, Compose typography falls back to system SansSerif, onboarding and settings are long form-like columns, the settings registry/module architecture does not exist, and the current Compose theme is only a small dark/light palette. There is no automated Compose screenshot-rendering baseline and no physical-device QA evidence.

The launcher now receives a localized product label and a SplashScreen + Material 3 DayNight window theme in this UX-00 change. The remaining foundation work is tracked below; this audit does not claim the UX-00 milestone complete.

## Verified findings

| ID | Review item | Source evidence | Result | Required follow-up |
|---|---|---|---|---|
| P1 | Legacy window theme | Manifest and NativeMainActivity | **Fixed in this change** — SplashScreen theme, Material 3 DayNight post-splash theme and edge-to-edge setup | Validate status/navigation bar insets in screenshot matrix and device QA |
| P2 | Legacy WebView activity / Settings | Manifest declares non-launcher MainActivity; AppNavigation routes to Compose SettingsScreen | **Partially confirmed** — Settings is native in current source; legacy activity/runtime remains declared | Close #47 after APK-path verification; retain legacy runtime only until NATIVE-14 |
| P3 | Duplicate boot receivers | Manifest registers Alarms and NativeReminderBootReceiver for boot/update | **Confirmed** | Make native receiver sole owner; prove idempotency; remove legacy receiver when safe |
| P4 | Exact alarm permission behavior | Manifest declares SCHEDULE_EXACT_ALARM; scheduler checks canScheduleExactAlarms() and falls back to inexact | **Partially implemented** | Add visible late-reminder state, one-tap system settings route and Permissions-center explanation |
| P5 | Product label mismatch | Manifest previously hardcoded «ژورنال تریدر» | **Fixed in this change** — localized app_name resources | Keep store/docs labels aligned |
| P6 | Documentation sprawl | Root AGENTS.md, Plan.md, docs/PLAN.md, docs/MASTER_ROADMAP.md and overlapping status documents | **Confirmed** | Make STATUS canonical; consolidate plans in a separate governance change |
| P7 | README preview provenance | README references vector artwork/UI concepts; no Roborazzi/Paparazzi dependency or screenshot-test source exists | **Confirmed** | Replace preview claims with real Compose render artifacts; label renders as non-device |
| P8 | Physical-device QA | STATUS has a Needs-User device checklist; no device run evidence found | **Confirmed — not performed** | Keep Samsung Galaxy A53 QA as Needs-User |
| P9 | Backup coverage | WellnessBackupSnapshot covers workouts, sets, hydration, nutrition and focus only | **Confirmed** | Unified versioned/checksummed backup across all Room tables and DataStore before public preview |
| P10 | Main protection | STATUS marks branch protection as owner-only; connector cannot administer rulesets | **Needs-User** | Apply required CI checks using docs/BRANCH_PROTECTION.md |
| P11 | Repository presentation | Repository API reports null description and empty topics; Pages is enabled but live deployment is not verified | **Confirmed / owner action pending** | Apply prepared profile metadata and verify Pages deployment |
| P12 | Bundled fonts | Type.kt uses FontFamily.SansSerif; no local font resources or OFL license files exist | **Confirmed** | Bundle Vazirmatn + Inter and SIL OFL texts; owner approval is not required |
| P13 | Review gates | Gradle config has no Detekt/ktlint configuration or package-boundary architecture test | **Confirmed** | Add static analysis, architecture tests and PR self-review gates |
| P14 | MT5 raw notification privacy | MtListener.java stores title and full notification text in SharedPreferences; manifest keeps service disabled | **Confirmed — service remains disabled** | Replace raw-text persistence with parsed fields/redacted excerpt, retention controls and delete-all action before opt-in |
| P15 | PR/issue review debt | Live GitHub listing shows 12 open PRs and 18 standalone open issues (30 combined open items) | **Counts differ from external snapshot** | Triage against active milestones; preserve product PRs and label/link remaining work |
| P16 | Scope expansion | Future desktop/platform requests exist; no reason to add network/live-price scope to this round | **Deferred by product constraint** | Desktop, multi-module Gradle, widgets, Wear and cloud/network features stay backlog-only |

## Visual debt inventory

| Debt | Evidence | Impact | Planned correction |
|---|---|---|---|
| Typography fallback | ui/theme/Type.kt uses system SansSerif | Persian glyph metrics vary by OEM; Latin/Persian hierarchy is inconsistent | Bundle Vazirmatn + Inter; centralize typography and tabular numeric styles |
| Minimal theme layer | ui/theme/Theme.kt and Color.kt | Only basic light/dark palettes; no semantic token matrix or AMOLED/accent modes | UX-01 token package with contrast-tested semantic roles |
| Form-like onboarding | ui/onboarding/OnboardingSettingsScreens.kt | User must type timezone and symbol; unrelated preferences share one scrolling form | UX-03 skippable visual onboarding and auto-detected defaults |
| Form-like Settings | Same file; save button and direct text fields | No instant apply, search, grouping or progressive disclosure | UX-02 registry-driven searchable settings |
| Fixed module switches | Settings and AppSettings.enabledModules | No typed registry, dependency resolution or lifecycle side effects | UX-02 module registry and data-preserving enable/disable |
| Screen-level styling | Compose screens repeat Column, Row, Card and Text patterns | Weak hierarchy and inconsistent visual rhythm | Shared component library and UI Gallery |
| Navigation not generated | ui/navigation/AppNavigation.kt | Destinations are hard-wired, not derived from enabled modules | Generate destinations and dashboard widgets from registry |
| No rendered visual baseline | No screenshot-test dependency/configuration found | CI cannot catch visual regressions | Roborazzi evaluation and stable JVM screenshot matrix |
| No local font assets | No res/font or third_party/licenses font files found | Typography fallback is platform-dependent | Add licensed font binaries and licenses |
| Legacy runtime still packaged | MainActivity.java, Alarms.java, assets/index.html | Unneeded runtime weight and duplicated lifecycle ownership | Remove only at NATIVE-14 after parity and migration gates |

## Baseline render status

- No baseline PNG renders were present or generated during this source audit.
- Roborazzi/Paparazzi is not configured in the inspected app Gradle file.
- Existing SVG/PNG artwork is not accepted as a real Compose screenshot.
- CI, JVM rendering and physical-device behavior are separate evidence classes. No device claim is made here.

## Prioritized implementation order

1. UX-00 foundations: audit, launcher theme/splash/label, font/license integration, screenshot-test infrastructure, lint guardrails.
2. UX-01 design system: semantic Light/Dark/AMOLED tokens, typography/formatters, components, motion, contrast and Gallery.
3. UX-02 modules + settings: registry, dependency behavior, typed DataStore schema, searchable native Settings; verify and close #47.
4. UX-03 onboarding/permissions: visual setup under 90 seconds, auto-detected defaults, consent-first permissions and fail-closed MT helper.
5. UX-04 dashboard/navigation: bento dashboard generated from enabled modules.
6. UX-05 trading: zero-manual trade entry, journal and analytics visual layer.
7. UX-06 life planner: timeline/ring and enabled lifestyle modules.
8. UX-07 quality pass: RTL, accessibility, motion, performance and real screenshot matrix.
9. Continue NATIVE-10…15 using the design system; safety prerequisites P3/P4/P9/P14 and unified backup must pass before any public Native preview.

## Validation boundary

- Source inspection: **PASS** for the files listed above.
- Local Gradle build/tests: **NOT RUN** in this environment.
- GitHub Actions on this topic branch: pending after commit.
- Physical device: **NOT TESTED**.
- Font bundling, screenshot matrix, visual QA scoring and full settings coverage: **OPEN**.


## Repository structure finding

**R17 — Root-level planning and workflow duplication (confirmed; corrected in PR #91).**

The root contained `Plan.md`, `ROADMAP.md`, `Reading.md`, `README-APK.md`, `MASTER_PROJECT_INSTRUCTIONS.md`, `DONATE.md` and an unused `workflow-copy.txt`, alongside required Gradle/build/runtime files. This made the canonical plan and workflow unclear. Durable material has been moved under `docs/`, duplicate aliases removed, and the obsolete workflow copy deleted. See [STRUCTURE.md](../STRUCTURE.md).
