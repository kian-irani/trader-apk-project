#!/usr/bin/env python3
"""Risk-based security and runtime-quality checks for the Native Android app."""
from __future__ import annotations

import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ANDROID = "{http://schemas.android.com/apk/res/android}"
MANIFEST = ROOT / "app/src/main/AndroidManifest.xml"
JAVA_ROOT = ROOT / "app/src/main/java/ir/trader/journal"
GRADLE = ROOT / "app/build.gradle"


def fail(message: str) -> None:
    print(f"ERROR: {message}", file=sys.stderr)
    raise SystemExit(1)


def main() -> None:
    try:
        manifest = ET.parse(MANIFEST).getroot()
    except (OSError, ET.ParseError) as exc:
        fail(f"cannot parse Android manifest: {exc}")

    permissions = {node.get(ANDROID + "name", "") for node in manifest.findall("uses-permission")}
    if "android.permission.INTERNET" in permissions:
        fail("local-first Native app must not request INTERNET")
    application = manifest.find("application")
    if application is None:
        fail("manifest application element is missing")
    if application.get(ANDROID + "allowBackup", "true").lower() != "false":
        fail("automatic cloud/device backup must remain disabled")
    if application.get(ANDROID + "usesCleartextTraffic", "false").lower() == "true":
        fail("cleartext network traffic must not be enabled")

    allowed_exported = {
        ("activity", ".NativeMainActivity"),
        ("activity", ".HealthPermissionRationaleActivity"),
        ("activity-alias", ".HealthPermissionUsageActivity"),
        ("service", ".Mt5NotificationListenerService"),
    }
    found_exported: set[tuple[str, str]] = set()
    for component in list(application):
        if component.tag not in {"activity", "activity-alias", "service", "receiver"}:
            continue
        name = component.get(ANDROID + "name", "")
        exported = component.get(ANDROID + "exported", "false").lower() == "true"
        if exported:
            key = (component.tag, name)
            if key not in allowed_exported:
                fail(f"unexpected exported Android component: {component.tag} {name}")
            found_exported.add(key)
        elif component.tag == "receiver" and name in {
            ".reminders.NativeReminderReceiver",
            ".reminders.ReminderActionReceiver",
            ".reminders.NativeReminderBootReceiver",
        } and component.get(ANDROID + "exported", "false").lower() != "false":
            fail(f"Native reminder receiver must not be exported: {name}")

    missing = allowed_exported - found_exported
    if missing:
        fail(f"required system-facing components missing or not explicitly exported: {sorted(missing)}")

    listener = next(
        (node for node in application.findall("service")
         if node.get(ANDROID + "name") == ".Mt5NotificationListenerService"),
        None,
    )
    if listener is None or listener.get(ANDROID + "permission") != "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE":
        fail("notification listener must be protected by BIND_NOTIFICATION_LISTENER_SERVICE")

    build = GRADLE.read_text(encoding="utf-8")
    if "minSdk 26" not in build or "targetSdk 36" not in build:
        fail("Android API floor/target must remain explicitly configured")
    if "JavaVersion.VERSION_17" not in build or "JvmTarget.JVM_17" not in build:
        fail("Java and Kotlin bytecode targets must remain aligned at 17")

    forbidden_runtime_patterns = {
        "runBlocking": "blocking coroutine bridge",
        "GlobalScope": "unstructured coroutine scope",
        "Thread.sleep(": "blocking thread sleep",
        "allowMainThreadQueries": "Room main-thread query allowance",
        "StrictMode.setThreadPolicy": "relaxed thread policy",
    }
    for source in JAVA_ROOT.rglob("*"):
        if source.suffix not in {".kt", ".java"}:
            continue
        text = source.read_text(encoding="utf-8")
        for token, description in forbidden_runtime_patterns.items():
            if token in text:
                fail(f"{description} found in production source: {source.relative_to(ROOT)}")

        if source.suffix == ".kt":
            delegated_state = re.findall(
                r"(?m)^\s*(val|var)\s+\w+(?:\s*:\s*[^=\n]+)?\s+by\s+"
                r"(?:remember|rememberSaveable|mutableStateOf|derivedStateOf|produceState)\b",
                text,
            )
            if delegated_state and "import androidx.compose.runtime.*" not in text:
                required_imports = {"getValue"}
                if "var" in delegated_state:
                    required_imports.add("setValue")
                missing_imports = sorted(
                    name for name in required_imports
                    if f"import androidx.compose.runtime.{name}" not in text
                )
                if missing_imports:
                    fail(
                        f"Compose delegated state in {source.relative_to(ROOT)} is missing "
                        f"runtime imports: {', '.join(missing_imports)}"
                    )

    service = (JAVA_ROOT / "Mt5NotificationListenerService.kt").read_text(encoding="utf-8")
    coordinator_path = JAVA_ROOT / "platform/Mt5NotificationCaptureCoordinator.kt"
    try:
        coordinator = coordinator_path.read_text(encoding="utf-8")
    except OSError as exc:
        fail(f"cannot read Native MT5 capture coordinator: {exc}")
    if "Log." in service or "android.util.Log" in service:
        fail("MT5 notification content must never be logged")
    if "Log." in coordinator or "android.util.Log" in coordinator:
        fail("MT5 notification content must never be logged by the capture coordinator")
    if "MessageDigest.getInstance(\"SHA-256\")" not in coordinator:
        fail("MT5 deduplication must use a one-way digest rather than storing raw notification text")
    if "payload.text" not in coordinator or "persistParsedEvent(deduplicationKey, event, capturedAtEpochMillis)" not in coordinator:
        fail("MT5 coordinator must persist structured parsed fields, never raw notification text")

    journal = JAVA_ROOT / "data/backup/FullAppRestoreJournal.kt"
    journal_text = journal.read_text(encoding="utf-8")
    if "noBackupFilesDir" not in journal_text or "AtomicFile" not in journal_text:
        fail("restore recovery journal must be atomic and excluded from Android cloud backup")

    localization_commands = [
        [
            sys.executable,
            str(ROOT / "scripts/validate_ui_localization.py"),
            "--paths",
            "navigation/AppDestination.kt",
            "navigation/AppNavigation.kt",
            "navigation/AppNavigationState.kt",
            "navigation/AppNavigationGraph.kt",
            "navigation/OnboardingRoutes.kt",
            "navigation/DailyRoutes.kt",
            "navigation/PersonalTradingRoutes.kt",
            "navigation/ReportsPlannerRoutes.kt",
            "wellness/WellnessScreens.kt",
            "wellness/WorkoutSection.kt",
            "wellness/HydrationNutritionSections.kt",
            "wellness/FocusSection.kt",
            "life/LifeScreens.kt",
            "life/SleepSection.kt",
            "life/HabitSection.kt",
            "life/ReminderSection.kt",
            "planner/TodayScreens.kt",
            "dashboard/DailyTimeline.kt",
            "trading/TradingScreens.kt",
            "trading/TradeSummarySection.kt",
            "trading/TradingScreenHeader.kt",
            "trading/TradeHistorySection.kt",
            "trading/TradeSetupAndMt5Sections.kt",
            "trading/Mt5InboxEditDialog.kt",
            "trading/Mt5NotificationDialogHost.kt",
            "trading/TradeEditorDialogs.kt",
            "trading/TradeManagementDialogHost.kt",
            "trading/SessionClockCard.kt",
            "personal/PersonalScreens.kt",
            "reports/LifeAndFinanceReportsScreen.kt",
            "settings/FullAppBackupScreen.kt",
            "onboarding/OnboardingProgressHeader.kt",
            "onboarding/NotificationListenerAccess.kt",
            "onboarding/OnboardingScreen.kt",
            "onboarding/SettingsControls.kt",
            "onboarding/SettingsModuleLabels.kt",
            "onboarding/SettingsModulesSection.kt",
            "onboarding/SettingsMt5ConsentSection.kt",
            "onboarding/SettingsPermissionCenter.kt",
            "onboarding/SettingsScreen.kt",
            "onboarding/SettingsSearchControls.kt",
            "onboarding/WelcomeTourScreen.kt",
            "planner/ChecklistScreens.kt",
            "planner/PlannerScreen.kt",
            "planner/PlannerTextFormatters.kt",
            "planner/TaskEditorDialog.kt",
            "planner/PlannerTemplateGenerationDialog.kt",
        ],
        [sys.executable, str(ROOT / "scripts/test_ui_localization.py")],
    ]
    for command in localization_commands:
        result = subprocess.run(command, cwd=ROOT, capture_output=True, text=True, check=False)
        if result.returncode != 0:
            fail((result.stdout + result.stderr).strip() or "Native UI localization policy failed")
        if result.stdout.strip():
            print(result.stdout.strip())

    print("OK: Native security boundaries, exported components, API targets, non-blocking runtime and private recovery journal")


if __name__ == "__main__":
    main()
