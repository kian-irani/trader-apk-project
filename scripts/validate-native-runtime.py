#!/usr/bin/env python3
"""Guard the Android APK against reintroducing the retired WebView runtime."""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MANIFEST = ROOT / "app/src/main/AndroidManifest.xml"
BUILD = ROOT / "app/build.gradle"
JAVA_ROOT = ROOT / "app/src/main/java/ir/trader/journal"
LEGACY_CLASSES = (
    "MainActivity.java",
    "Alarms.java",
    "MtListener.java",
    "Notes.java",
)


def fail(message: str) -> None:
    print(f"ERROR: {message}", file=sys.stderr)
    raise SystemExit(1)


def main() -> None:
    manifest = MANIFEST.read_text(encoding="utf-8")
    build = BUILD.read_text(encoding="utf-8")

    if 'android:name=".NativeMainActivity"' not in manifest:
        fail("NativeMainActivity must remain the Android application entry point")
    if 'android:name=".MainActivity"' in manifest or 'android:name=".Alarms"' in manifest:
        fail("retired WebView Activity or legacy alarm receiver remains declared")
    for required in (
        'android:name=".Mt5NotificationListenerService"',
        'android:name=".reminders.NativeReminderReceiver"',
        'android:name=".reminders.ReminderActionReceiver"',
        'android:name=".reminders.NativeReminderBootReceiver"',
    ):
        if required not in manifest:
            fail(f"required Native component missing from manifest: {required}")

    for name in LEGACY_CLASSES:
        if (JAVA_ROOT / name).exists():
            fail(f"retired Android runtime class still exists: {name}")

    for source in JAVA_ROOT.rglob("*"):
        if source.suffix not in {".kt", ".java"}:
            continue
        text = source.read_text(encoding="utf-8")
        if re.search(r"import\\s+android\\.webkit\\.|@JavascriptInterface|\\bnew\\s+WebView\\b", text):
            fail(f"WebView/JavaScript bridge API remains in Android runtime source: {source.relative_to(ROOT)}")

    if not re.search(r"assets\\.srcDirs\\s*=\\s*\\[\\s*\\]", build):
        fail("legacy Web/PWA asset mirror must not be packaged into the Native Android APK")

    print("OK: Native-only Android entry point; WebView bridge and legacy asset packaging are retired")


if __name__ == "__main__":
    main()
