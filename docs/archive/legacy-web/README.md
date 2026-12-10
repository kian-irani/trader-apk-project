# Archived Legacy Web/PWA and regression harness

This directory preserves the former WebView/PWA reference implementation and its Node.js regression tests for historical analysis only.

- `web/`: frozen legacy web source.
- `android-assets/`: the old Android WebView asset mirror. It is **not** packaged in the Native APK.
- `tests/`: all ten historical JavaScript regression suites.
- `scripts/`: syntax, regression and old mirror-sync helpers. The mirror-sync helper only targets this archive.
- `workflows/web-validation.yml`: retired workflow preserved as historical evidence; it is not an active GitHub Actions workflow.

The supported Android product is Native Kotlin/Jetpack Compose. Do not add product features here, restore these files to `app/src/main/assets/`, or reconnect this archive to the APK build.

Run the preserved checks from any working directory:

```bash
bash docs/archive/legacy-web/scripts/check-legacy-js-syntax.sh
bash docs/archive/legacy-web/scripts/test-legacy-js.sh
```

Changes under this archive trigger the path-filtered **Legacy archive regression** workflow. The Heavy validation workflow also runs the same archived syntax and regression checks.
