# Flagship 2026 — Product Requirements and Delivery Contract

## Product outcome
Trader Journal / Life & Trading Assistant is a premium, fully native Android product combining trading journal, trading dashboard and life-routine planning. It is offline-first, private by default, bilingual Persian/English, RTL/LTR, modular and adaptive from phone to desktop-class layouts.

## Non-negotiable constraints
- Native Android runtime: Kotlin, Jetpack Compose and Material 3. No WebView/hybrid wrapper in final app.
- Incremental migration; preserve Room data through tested migrations; backup/export/import is mandatory.
- No analytics, tracking, mandatory accounts or network dependency for core workflows.
- Explain permissions before requesting them; request only when the feature is enabled.
- All strings localized; support Jalali/Gregorian calendar and Persian/Latin digits.
- Avoid technical/free-text input where app context can infer or offer structured controls.
- Defaults make the app usable immediately; risky changes support undo and validation.
- MT4/MT5 ingestion is read-only and never executes broker actions.

## Zero-manual-input interaction
Use pickers, sliders, steppers, chips, segmented controls, switches, visual timelines, smart defaults and import. Auto-detect locale, timezone, time format, currency, first day of week, MetaTrader packages and recent symbols. Auto-fill trades from notifications/statements; review only ambiguous data. Generate/reschedule routines from sleep, chart hours and fixed tasks. Numeric trading keypad supports large keys, +/- nudges, last-trade reuse and payload auto-fill. Every input has defaults, undo, friendly validation, haptics and >=48dp targets. Import MT4/MT5 CSV/HTML with automatic mapping and preview.

## Onboarding
Animated native splash and welcome/restore carousel; auto-picked language/region, calendar and digits; module presets and live preview; trading profile and risk/session controls; daily rhythm timeline; MetaTrader detection, consent helper and live test; permission center with OEM guidance; theme preview, optional name/avatar and tailored dashboard; setup completeness meter; editable settings; coach marks and What's New.

## Runtime feature modules
Registry metadata includes localized identity, dependencies, defaults, permissions, settings, destinations, widgets, channels, workers and data. Modules: Trading Journal (core), MT Auto-Logging, Analytics, Goals, Rules & Discipline, Routine Planner, Checklists & Habits, Health, Sport, Study, Watchlist/Prices, Alerts Hub, Backup/Sync and Screenshots Vault. Disabling hides navigation/widgets/actions/channels/reminders/workers but preserves stored data; re-enable restores it. Dependency dialogs can enable prerequisites. Navigation has max five primary destinations plus More; reorder/pin widgets.

## Settings
Searchable settings hub with profile, modules, appearance, trading, routine, notifications, privacy/security, data, accessibility and about. Typed/versioned DataStore; immediate apply; undo; reset section; permission dashboard. Export/import JSON/CSV/PDF, MT4/MT5 statements, encrypted backup, storage usage and per-module clear with explicit confirmation. Shared settings logic for desktop presentation.

## Visual system
Material 3 Expressive base with light/dark/AMOLED semantic tokens and 8+ accents. Default navy/charcoal + green/yellow; profit/loss and color-blind-safe palettes; WCAG AA. Local Vazirmatn, Inter/Plus Jakarta Sans and JetBrains Mono/tabular numbers. Reusable Compose components, custom Canvas charts, motion respecting Reduce Motion, personalized bento dashboard, adaptive phone/foldable/tablet/desktop layouts, keyboard/mouse, widgets, shortcuts and rich notifications. Original vector logo, adaptive/monochrome icons and illustrations.

## Smart systems
Pluggable multi-language MT4/MT5 parsers, confidence scoring, deduplication, offline queue, test corpus and privacy-safe diagnostics. On-device rule-based insights with evidence. Constraint-based planner with conflicts and auto-rescheduling. Alert engine with exact alarms, WorkManager fallback, Doze/OEM handling, quiet hours and snooze. Room indices/paging/search, soft-delete/undo, safe background writes and encrypted backups. Local crash log viewer without third-party crash analytics. Unit, migration, Compose UI and screenshot tests.

## Desktop
If a desktop target already exists, upgrade it; otherwise assess Compose Multiplatform Desktop after Android core stabilizes. Share design tokens/settings/domain logic; provide sidebar, multi-pane, shortcuts, adaptive window and file drag/drop. Do not claim desktop support until runnable target and CI exist.

## Delivery phases
0. Audit/build foundation: FLAG-00-01..03 and BUILD-01..08.
1. Design system: FLAG-01-01..04.
2. Settings/module registry: FLAG-02-01..04.
3. Onboarding/permissions: FLAG-03-01..04.
4. Dashboard/journal/trading/analytics: FLAG-04-01..04.
5. Remaining modules: FLAG-05-01..06.
6. Smart engines/import: FLAG-06-01..06.
7. Motion/accessibility/performance/adaptive integrations: FLAG-07-01..05.
8. Tests/release/docs/store assets: FLAG-08-01..05.

## Acceptance criteria
- Onboarding <90 seconds without typing except optional name.
- Modules disable in two taps, remove active UI/work/reminders and preserve data.
- No technical input fields where pickers/autodetection/import are possible.
- Settings searchable and cover all required domains.
- FA/EN, RTL/LTR, light/dark/AMOLED, accessibility and reduced motion work.
- App fully native, offline-first, builds cleanly, passes tests/lint and starts quickly.
- Existing user data survives upgrades.
- Each phase builds, tests and launches before next begins.
- Final report includes phase outcomes, decisions, incomplete items/reasons, screenshot paths, build/run/test instructions and prioritized backlog.
