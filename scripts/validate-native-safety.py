#!/usr/bin/env python3
"""Validate Native MT5 consent, notification-ingestion and local-only safety contracts."""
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

    if application.get(ANDROID + "allowBackup", "true").lower() != "false":
        fail("automatic backup must remain disabled until a user-controlled backup/restore flow is implemented")
    if application.get(ANDROID + "fullBackupContent") != "@xml/backup_rules":
        fail("legacy backup rules must be explicitly configured")
    if application.get(ANDROID + "dataExtractionRules") != "@xml/data_extraction_rules":
        fail("Android 12+ backup and device-transfer rules must be explicitly configured")

    expected_domains = {"root", "file", "database", "sharedpref", "external"}
    for relative, sections in (
        ("app/src/main/res/xml/backup_rules.xml", ("full-backup-content",)),
        ("app/src/main/res/xml/data_extraction_rules.xml", ("cloud-backup", "device-transfer")),
    ):
        try:
            rules = ET.parse(ROOT / relative).getroot()
        except (OSError, ET.ParseError) as exc:
            fail(f"cannot parse {relative}: {exc}")
        for section_name in sections:
            section = rules.find(section_name) if section_name != "full-backup-content" else rules
            if section is None:
                fail(f"{relative} is missing {section_name}")
            excluded = {
                node.get("domain")
                for node in section.findall("exclude")
                if node.get("path") == "."
            }
            if not expected_domains.issubset(excluded):
                fail(f"{relative}:{section_name} must exclude all local data domains")

    listener = next(
        (
            node
            for node in application.findall("service")
            if node.get(ANDROID + "name") == ".Mt5NotificationListenerService"
        ),
        None,
    )
    if listener is None:
        fail("Native Mt5NotificationListenerService declaration is missing")
    if listener.get(ANDROID + "permission") != "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE":
        fail("Native MT5 listener must require BIND_NOTIFICATION_LISTENER_SERVICE")
    if listener.get(ANDROID + "enabled", "false").lower() != "true":
        fail("Native MT5 listener must be discoverable in Android notification access settings")
    if listener.get(ANDROID + "exported", "false").lower() != "true":
        fail("Native MT5 listener must be bindable by the Android system")

    legacy_listener = next(
        (
            node
            for node in application.findall("service")
            if node.get(ANDROID + "name") == ".MtListener"
        ),
        None,
    )
    if legacy_listener is not None:
        fail("Legacy raw-text MtListener must not be registered in the Native manifest")

    service_source = ROOT / "app/src/main/java/ir/trader/journal/Mt5NotificationListenerService.kt"
    try:
        service_code = service_source.read_text(encoding="utf-8")
    except OSError as exc:
        fail(f"cannot read Native MT5 listener source: {exc}")
    for required in (
        "settings.settings.first().autoJournalEnabled",
        "Mt5NotificationSourceFilter.accepts(sbn.packageName)",
        "Mt5NotificationParser.parse(text, postedAt)",
        "inbox.capture(",
        "MessageDigest.getInstance(\"SHA-256\")",
    ):
        if required not in service_code:
            fail(f"Native MT5 listener is missing required opt-in/structured-ingestion guard: {required}")
    # Consent must be checked before reading notification content and re-checked before persistence.
    first_consent = service_code.find("settings.settings.first().autoJournalEnabled")
    extras_access = service_code.find("notification.extras")
    parser_call = service_code.find("Mt5NotificationParser.parse(text, postedAt)")
    consent_positions = []
    cursor = 0
    while True:
        position = service_code.find("settings.settings.first().autoJournalEnabled", cursor)
        if position < 0:
            break
        consent_positions.append(position)
        cursor = position + 1
    capture_call = service_code.find("inbox.capture(")
    if len(consent_positions) < 2 or not (
        first_consent < extras_access < parser_call < consent_positions[1] < capture_call
    ):
        fail("MT5 consent must be checked before reading notification content and again before persistence")
    if "serviceScope.cancel()" not in service_code:
        fail("Native MT5 listener must cancel its service scope on destruction")

    for forbidden in ("SharedPreferences", "putString(", "Log.d(", "Log.i(", "Log.e("):
        if forbidden in service_code:
            fail(f"Native MT5 listener must not persist/log raw notification content: {forbidden}")

    access_source = ROOT / "app/src/main/java/ir/trader/journal/ui/onboarding/NotificationListenerAccess.kt"
    settings_source = ROOT / "app/src/main/java/ir/trader/journal/ui/onboarding/OnboardingSettingsScreens.kt"
    trading_source = ROOT / "app/src/main/java/ir/trader/journal/ui/trading/TradingScreens.kt"
    navigation_source = ROOT / "app/src/main/java/ir/trader/journal/ui/navigation/AppNavigation.kt"
    try:
        access_code = access_source.read_text(encoding="utf-8")
        settings_code = settings_source.read_text(encoding="utf-8")
        trading_code = trading_source.read_text(encoding="utf-8")
        navigation_code = navigation_source.read_text(encoding="utf-8")
    except OSError as exc:
        fail(f"cannot read Native MT5 user-flow source: {exc}")
    if "NotificationListenerAccess.openSettings(context)" not in settings_code:
        fail("Settings must expose the Android notification-listener access flow")
    if "NotificationListenerAccess.isEnabled(context)" not in settings_code:
        fail("Settings must show actual Android notification-listener access state")
    if "Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS" not in access_code:
        fail("Notification access helper must open Android's listener settings")
    if "autoJournalEnabled" not in settings_code or "enabled = journalConsent" not in settings_code:
        fail("Android listener access must be gated by the user's in-app MT5 consent")
    for required in ("onReviewNotification", "onDiscardNotification", "onEditNotification", "pendingNotifications"):
        if required not in trading_code or required not in navigation_code:
            fail(f"MT5 pending inbox UI is not fully wired: {required}")

    print("OK: no INTERNET permission; MT5 capture requires Android listener grant + in-app consent, exact package filtering and Native inbox review UI")


if __name__ == "__main__":
    main()
