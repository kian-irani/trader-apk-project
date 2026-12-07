#!/usr/bin/env python3
"""Guard the Java/Kotlin compatibility surface until the legacy runtime is retired."""
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "app/src/main/java/ir/trader/journal/MtListener.java"
KOTLIN = ROOT / "app/src/main/java/ir/trader/journal/Mt5NotificationListenerService.kt"
MANIFEST = ROOT / "app/src/main/AndroidManifest.xml"


def fail(message: str) -> None:
    print(f"ERROR: {message}", file=sys.stderr)
    raise SystemExit(1)


if not JAVA.is_file():
    fail("legacy Java MtListener compatibility class was removed before NATIVE-14")
java = JAVA.read_text(encoding="utf-8")
if not re.search(r"public\s+class\s+MtListener\s+extends\s+NotificationListenerService", java):
    fail("MtListener Java class declaration is missing")
if not re.search(r"static\s+SharedPreferences\s+prefs\s*\(\s*Context\s+\w+\s*\)", java):
    fail("MtListener.prefs(Context) compatibility API is missing")

if not KOTLIN.is_file():
    fail("new Kotlin MT5 listener implementation is missing")
kotlin = KOTLIN.read_text(encoding="utf-8")
if "class Mt5NotificationListenerService" not in kotlin:
    fail("new Kotlin listener must use the distinct Mt5NotificationListenerService name")
if re.search(r"class\s+MtListener\b", kotlin):
    fail("duplicate Kotlin MtListener class conflicts with Java compatibility API")

try:
    manifest = ET.parse(MANIFEST).getroot()
except (OSError, ET.ParseError) as exc:
    fail(f"manifest parse failed: {exc}")
android = "{http://schemas.android.com/apk/res/android}"
application = manifest.find("application")
listeners = [
    node for node in application.findall("service")
    if node.get(android + "name") == ".MtListener"
]
if len(listeners) != 1:
    fail("manifest must contain exactly one legacy MtListener declaration")
if listeners[0].get(android + "enabled", "true").lower() != "false":
    fail("MT5 listener must remain disabled until consent and review UX are complete")

print("OK: Java/Kotlin listener compatibility is preserved; MT5 ingestion remains fail-closed")
