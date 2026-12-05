# PHASE 26 — CI/CD Stabilization Preview

**Version:** `0.26.0-preview.1`  
**GitHub tag:** `v0.26.0-preview.1`  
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
- PR #19 adds the reusable skill and versioned preview release pipeline; its final CI results and merge SHA are recorded in the Plan after verification.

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
