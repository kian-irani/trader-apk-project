# Localization and RTL

Persian is the primary product language. English is supported in repository documentation; the Android UI is Persian-first and uses Android RTL support.

## UI rules
- Use Android string resources for user-facing copy; do not hardcode new visible strings in Kotlin.
- Keep technical identifiers, symbols, prices, paths and code in LTR spans/containers.
- Test Persian numerals, decimal separators, dates and timezones deliberately.
- Avoid concatenating translated fragments; use complete localized sentences.
- Keep content descriptions meaningful for screen readers.
- Verify navigation order and icon direction in RTL.
- Trading profile management, trade-editor profile selection and Trade Edit Slice C have paired Persian/English resources for profile states, closed-trade revision fields/history, manual price, validation/feedback and clear actions; the connected TradingScreen host uses these localized content components, including the MT5 ticket label and session-clock TalkBack separator. DesignSystemGallery copy and shared metric/stat/stepper accessibility announcements now use paired resources. DateFormatter now loads paired Jalali month/weekday arrays and locale-specific long-date, month/year and duration patterns for Planner, Today and Wellness; Sleep, active/completed Workout, Focus, Hydration and Nutrition timestamps use the active app locale. MT5 preview change announcements use complete paired TalkBack sentences. Compose regressions cover Persian and English date/time output. Financial inputs and displayed financial amounts use LTR presentation; Personal Finance summary/list values use ISO currency fraction digits with active-locale digits and grouping, while editable amount entry retains its existing normalization/parser; Planner, Daily Checklist and Today progress counters/percentages use the shared locale-aware number formatter; Life habit progress and sleep-duration values also use active-locale digits; Persian/Arabic habit target digits and decimal separators normalize before parsing, while numeric input is LTR; report values use active-locale digits with stable grouping and decimal separators; both resource files currently contain 1146 unique keys with exact key and formatting-placeholder parity, checked by the Fast Gate. Personal/Finance, Life/Wellness/Finance Reports, FullAppBackupScreen and Onboarding/Settings use paired string resources for visible labels, fields, metrics, validation, errors, restore warnings, bilingual search aliases and permission/consent states, with Compose coverage for English and Persian locales.

## Repository docs
- English README: `README.md`
- Persian README: `README.fa.md`
- Keep feature status, safety boundaries, donation address/network and release state equivalent in both languages. Planner and Daily Checklist screens now use paired resources for screen labels, progress summaries, task states and empty/loading states; their main-screen source files are included in the localization scanner. Planner TaskEditorDialog and PlannerTemplateGenerationDialog now use paired resources for all visible copy, validation and preview/confirmation states; all five Planner source files are included in the scoped localization scanner.
- MT5 inbox edit and notification confirmation dialogs now use paired resources for validation, account matching, user confirmation and review-history warnings; their production source files are included in the scoped localization scanner.
