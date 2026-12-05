# PHASE 26 — CI/CD Stabilization Preview

**Preview series:** `0.26.0-preview.1`, `0.26.0-preview.2`  
**GitHub tags:** `v0.26.0-preview.1`, `v0.26.0-preview.2`  
**Release type:** unsigned Android Debug APK preview; not production-signed.

## Delivered

- Confirmed the previous red Release workflow was caused by missing GitHub Actions Secret `KEYSTORE_B64`, not an Android compiler failure.
- Separated the signed Production Release workflow from ordinary pushes; signed Release now runs manually and validates signing secrets/keystore before Gradle.
- Enabled Android Debug APK and JavaScript syntax/unit tests on Pull Requests.
- Kept Debug builds independent of signing secrets.
- Added the reusable GitHub Project Phase Delivery skill and mandatory Plan-first/commit-as-you-go/phase release rules.
- Added a versioned preview workflow that runs all JavaScript suites, builds a versioned APK, calculates SHA-256 and publishes a GitHub prerelease.

## Validation evidence

- PR #18 merge commit: `6091cd18d5de70570153073b4687f815282f9192`.
- JavaScript CI on main: run [47573370248](https://github.com/kian-irani/trader-apk-project/actions/runs/47573370248) — PASS.
- Android Debug Build on main: run [47573370260](https://github.com/kian-irani/trader-apk-project/actions/runs/47573370260) — PASS.
- PR #19 and PR #21 delivered the reusable skill, static validation and CodeQL pipeline; final main checks are recorded in `docs/PLAN.md`.

## Important limitations

- The APK published from this workflow is an unsigned Debug build intended for preview/testing.
- It is not a production-signed APK and must not be described as a production release.
- A production Release still requires valid GitHub Actions Secrets and the separate manual Release workflow.
- No MT5 order or position automation was added.


## Published preview evidence

- Release: https://github.com/kian-irani/trader-apk-project/releases/tag/v0.26.0-preview.1
- Workflow run: `47574052781` — success.
- Source SHA: `ac709595a175d955ac0b2a97c547c1a7768d84fa`.
- Artifact ID: `15955841310`.
- APK SHA-256: `efccad3c3a1f09213b950e7f4961ab47b8b4d75a27aa7e84633bdc6f8cd627d6`.
- This is an unsigned Debug APK for preview/testing, not a production-signed release.


## Preview 0.26.0-preview.2 evidence

- Release: https://github.com/kian-irani/trader-apk-project/releases/tag/v0.26.0-preview.2
- Workflow run: `47575354843` — success.
- Source SHA: `30bd9264f7c5c1eeba5156024761a0eae3844da3`.
- Artifact ID: `15955922994`.
- APK SHA-256: `725187d74981ae197fb3a9f5250660ad6d7e169c9a742a2d3477c4ce1d19a169`.
- This is an unsigned Debug APK for preview/testing only, not a production-signed release.

## Final phase disposition

- PHASE 26 is complete. PRs #18 through #21 were merged; final main checks are JavaScript run `47575197990`, Android Debug run `47575198015`, and CodeQL run `47575197979` (all PASS).
- Dependency Review is not available because GitHub reports the repository Dependency Graph is not enabled/supported. The app module currently has no third-party runtime dependency. Reassess dependency scanning before or when introducing one.
- Both published APKs are unsigned Debug previews for testing, not production-signed releases.
