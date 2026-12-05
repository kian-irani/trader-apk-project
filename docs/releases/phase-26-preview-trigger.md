# Phase 26 preview build trigger

- Preview tag: `v0.26.0-preview.1`
- Version name: `0.26.0-preview.1`
- Main source commit: `ac709595a175d955ac0b2a97c547c1a7768d84fa`
- Purpose: trigger the verified phase-preview workflow from the merged main source.
- The release workflow builds an unsigned Debug APK, runs all JavaScript suites, calculates SHA-256 and publishes a GitHub prerelease.
