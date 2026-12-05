# Changelog

All notable project changes are recorded here. Preview builds are not production-signed releases.

## [0.26.0-preview.1] — 2026-12-05

### Added
- Reusable GitHub Project Phase Delivery skill at `.github/skills/github-project-phase-delivery/SKILL.md`.
- Mandatory Plan-first workflow, per-task commits, next-session handoff and phase release policy.
- Versioned GitHub prerelease workflow for unsigned Android Debug APK previews.
- Gradle support for explicit `APP_VERSION_NAME` and globally unique CI `versionCode` derived from `GITHUB_RUN_ID`.

### Fixed
- Normal pushes no longer run the signed Release workflow or fail due to missing signing secrets.
- Android Debug Build and JavaScript syntax/unit tests run independently of production signing secrets on pull requests.
- Signed Production Release validates secrets and keystore before Gradle.

### Validation
- JavaScript syntax and six Node.js test suites passed.
- Android Debug APK build passed.
- Phase Preview workflow run [47574052781](https://github.com/kian-irani/trader-apk-project/actions/runs/47574052781) passed.
- APK SHA-256: `efccad3c3a1f09213b950e7f4961ab47b8b4d75a27aa7e84633bdc6f8cd627d6`.

### Notes
- This is an unsigned Debug preview for testing only, not a production-signed APK.
- PHASE 26 was subsequently completed; see the `0.26.0-preview.2` entry and `docs/PLAN.md` for final evidence.


## [0.26.0-preview.2] — 2026-12-05

### Added
- Structural HTML/CSS checks for the WebView entry document.
- actionlint validation for all GitHub Actions workflow files.
- CodeQL analysis for Java/Kotlin and JavaScript/TypeScript.
- Explicit manual Gradle build in the CodeQL Java job.

### Validation
- Main JavaScript Tests: run `47575197990` — PASS.
- Main Android Debug Build: run `47575198015` — PASS.
- Main CodeQL Security Analysis: run `47575197979` — PASS.
- Preview release workflow: run `47575354843` — PASS.
- APK SHA-256: `725187d74981ae197fb3a9f5250660ad6d7e169c9a742a2d3477c4ce1d19a169`.

### Notes
- This is an unsigned Debug preview for testing only, not a production-signed APK.
- Dependency Review is unavailable because repository Dependency Graph is not enabled/supported; no third-party runtime dependencies are currently declared in the app module. Reassess dependency scanning before introducing dependencies.
- PHASE 26 is complete; see `docs/PLAN.md` and `docs/releases/phase-26.md` for the final phase record.
