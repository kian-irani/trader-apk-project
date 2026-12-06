#!/usr/bin/env python3
"""Fail closed on notification ingestion until Native consent controls are implemented."""
from __future__ import annotations

import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MANIFEST = ROOT / "app" / "src" / "main" / "AndroidManifest.xml"
ANDROID = "{http://schemas.android.com/apk/res/android}"


def fail(message: str) -> None:
    print(f"ERROR: {message}", file=sys.stderr)
    raise SystemExit(1)


def main() -> None:
    try:
        root = ET.parse(MANIFEST).getroot()
    except (OSError, ET.ParseError) as exc:
        fail(f"cannot parse Android manifest: {exc}")

    permissions = {
        node.get(ANDROID + "name", "")
        for node in root.findall("uses-permission")
    }
    if "android.permission.INTERNET" in permissions:
        fail("INTERNET permission is not allowed for the local-first MVP")

    application = root.find("application")
    if application is None:
        fail("application element is missing")

    listener = next(
        (
            node
            for node in application.findall("service")
            if node.get(ANDROID + "name") == ".MtListener"
        ),
        None,
    )
    if listener is None:
        fail("MtListener declaration is missing; review the Native integration contract")
    if listener.get(ANDROID + "permission") != "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE":
        fail("MtListener must require BIND_NOTIFICATION_LISTENER_SERVICE")
    if listener.get(ANDROID + "enabled", "true").lower() != "false":
        fail(
            "MtListener must remain disabled until Native Settings implements explicit opt-in, "
            "queue review/retention and consent tests"
        )

    print("OK: no INTERNET permission; MT5 notification ingestion remains disabled pending explicit Native opt-in")


if __name__ == "__main__":
    main()
