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
    coordinator_source = ROOT / "app/src/main/java/ir/trader/journal/platform/Mt5NotificationCaptureCoordinator.kt"
    try:
        service_code = service_source.read_text(encoding="utf-8")
        coordinator_code = coordinator_source.read_text(encoding="utf-8")
    except OSError as exc:
        fail(f"cannot read Native MT5 capture source: {exc}")

    # The Android service owns lifecycle/callback filtering. The coordinator owns the
    # fail-closed read/parse/recheck/persist sequence so that it can be unit tested without
    # constructing Android NotificationListenerService.
    for required in (
        "Mt5NotificationSourceFilter.accepts(sbn.packageName)",
        "captureCoordinator.capture(",
        "notificationPayload = {",
        "serviceScope.coroutineContext.cancelChildren()",
        "serviceScope.cancel()",
    ):
        if required not in service_code:
            fail(f"Native MT5 listener is missing required lifecycle/callback guard: {required}")

    source_guard = service_code.find("Mt5NotificationSourceFilter.accepts(sbn.packageName)")
    launch_callback = service_code.find("serviceScope.launch")
    if source_guard < 0 or launch_callback < 0 or source_guard > launch_callback:
        fail("Native MT5 listener must reject unrelated source packages before scheduling callback work")

    for required in (
        "Mt5NotificationSourceFilter.accepts(sourcePackage)",
        "Mt5NotificationCapturePolicy.canCapture(",
        "notificationPayload()",
        "Mt5NotificationParser.parse(payload.text, payload.postedAtEpochMillis)",
        "return persistParsedEvent(deduplicationKey, event, capturedAtEpochMillis)",
        "MessageDigest.getInstance(\"SHA-256\")",
    ):
        if required not in coordinator_code:
            fail(f"Native MT5 capture coordinator is missing required opt-in/structured-ingestion guard: {required}")

    consent_call = "hasCaptureConsent(sourcePackage)"
    consent_positions = []
    cursor = 0
    while True:
        position = coordinator_code.find(consent_call, cursor)
        if position < 0:
            break
        consent_positions.append(position)
        cursor = position + len(consent_call)
    payload_read = coordinator_code.find("notificationPayload()")
    parser_call = coordinator_code.find("Mt5NotificationParser.parse(payload.text, payload.postedAtEpochMillis)")
    persist_call = coordinator_code.find("return persistParsedEvent(deduplicationKey, event, capturedAtEpochMillis)")
    if len(consent_positions) < 2 or not (
        consent_positions[0] < payload_read < parser_call < consent_positions[1] < persist_call
    ):
        fail("MT5 capture must check both consent gates before reading payload and re-check them before persistence")

    policy_start = coordinator_code.find("private suspend fun hasCaptureConsent")
    policy_end = coordinator_code.find("private fun digest", policy_start)
    policy_code = coordinator_code[policy_start:policy_end]
    if not all(
        required in policy_code
        for required in ("isAndroidListenerEnabled()", "isInAppConsentEnabled()")
    ):
        fail("MT5 capture coordinator must require both Android listener grant and in-app consent")

    for source_name, source_code in (
        ("Native MT5 listener", service_code),
        ("Native MT5 capture coordinator", coordinator_code),
    ):
        for forbidden in ("SharedPreferences", "putString(", "Log.d(", "Log.i(", "Log.e("):
            if forbidden in source_code:
                fail(f"{source_name} must not persist/log raw notification content: {forbidden}")

    access_source = ROOT / "app/src/main/java/ir/trader/journal/ui/onboarding/NotificationListenerAccess.kt"
    settings_directory = ROOT / "app/src/main/java/ir/trader/journal/ui/onboarding"
    trading_directory = ROOT / "app/src/main/java/ir/trader/journal/ui/trading"
    navigation_directory = ROOT / "app/src/main/java/ir/trader/journal/ui/navigation"
    try:
        access_code = access_source.read_text(encoding="utf-8")
        # Consent UI is allowed to move between focused screen files. Validate the package
        # contract, not one historical oversized filename, so future extractions stay safe.
        settings_files = sorted(settings_directory.glob("*.kt"))
        trading_files = sorted(trading_directory.glob("*.kt"))
        if not settings_files or not trading_files:
            fail("Native MT5 user-flow source packages are empty")
        settings_code = "\n".join(path.read_text(encoding="utf-8") for path in settings_files)
        trading_code = "\n".join(path.read_text(encoding="utf-8") for path in trading_files)
        # Route wiring is split across feature registrars; validate the package contract rather than a legacy root filename.
        navigation_files = sorted(navigation_directory.glob("*.kt"))
        if not navigation_files:
            fail("Native navigation source package is empty")
        navigation_code = "\n".join(path.read_text(encoding="utf-8") for path in navigation_files)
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
