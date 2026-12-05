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
- PHASE 26 remains open for automated HTML/CSS/workflow lint and security/dependency scanning.
