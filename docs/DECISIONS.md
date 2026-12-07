# Decision Log

## DEC-2026-12-07-001 — Native Flagship 2026 baseline
- Status: Accepted.
- Decision: Treat the user's Flagship 2026 specification as the product requirements baseline, executed in Phases 0–8 in docs/PRODUCT_REQUIREMENTS_2026.md.
- Constraints: Native Android runtime; Kotlin/Compose/Material 3; no WebView in final runtime; preserve user data; tested Room migrations; local-first/private-by-default; Persian/English RTL/LTR; no mandatory accounts or analytics.
- Trade-off: Keep the existing single Gradle app module until dependency boundaries and build performance justify extraction. Avoid risky broad multi-module conversion during active delivery.
- Acceptance: Each phase builds, tests and launches before the next phase begins.

## DEC-2026-12-07-002 — Prevent build failures before CI
- Status: Accepted.
- Evidence: Run 47841126515 failed at :app:compileDebugJavaWithJavac with four unresolved calls to MtListener.prefs(Context) from MainActivity.java and Alarms.java after the Java class was replaced with a Kotlin class.
- Root cause: Class replacement occurred without a repository-wide call-site/interop audit or compile check before committing.
- Prevention: Preserve the Java compatibility class until legacy WebView/Bridge and Alarms references are retired; give the new Kotlin service a distinct class name; add a regression guard and compile Java/Kotlin on the exact PR head.
- Do not add a compatibility method that reintroduces raw notification storage into the new pipeline.

## DEC-2026-12-07-003 — Incremental architecture
- Status: Accepted.
- Decision: Keep the existing native Compose app in its current Gradle module while introducing explicit feature/domain/data boundaries. Gradle module extraction is a separate, tested migration.
- Rationale: A broad multi-module conversion increases build and dependency risk without immediate user value.

## DEC-2026-12-07-004 — Safe MT5 activation
- Status: Accepted.
- Decision: Keep MT5 listener disabled until in-app consent, Android Notification Access, review/edit/discard UX, permission revocation handling, parser corpus and tests all pass.
- Safety: Read-only ingestion only; no order placement, modification or closure.
