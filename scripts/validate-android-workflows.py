#!/usr/bin/env python3
"""Prevent Android workflow toolchain and regression-command drift."""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WORKFLOWS = (
    ".github/workflows/ci.yml",
    ".github/workflows/codeql.yml",
    ".github/workflows/build.yml",
    ".github/workflows/phase-preview-release.yml",
)
ANDROID_SDK = "platforms;android-36"
GRADLE_SETUP = "uses: gradle/actions/setup-gradle@"
WRAPPER_COMMAND = "./gradlew"
ROOM_PREFLIGHT = "python3 scripts/validate-room-schemas.py"
LEGACY_WORKFLOWS = (
    ".github/workflows/ci.yml",
    ".github/workflows/build.yml",
    ".github/workflows/phase-preview-release.yml",
)
LEGACY_SCRIPTS = (
    "bash scripts/check-legacy-js-syntax.sh",
    "bash scripts/test-legacy-js.sh",
)


def fail(message: str) -> None:
    print(f"ERROR: {message}", file=sys.stderr)
    raise SystemExit(1)


def main() -> None:
    wrapper = ROOT / "gradle/wrapper/gradle-wrapper.properties"
    if not wrapper.is_file() or "gradle-8.14.8-" not in wrapper.read_text(encoding="utf-8"):
        fail("committed Gradle Wrapper must remain pinned to 8.14.8 until an approved toolchain update")

    for relative in WORKFLOWS:
        path = ROOT / relative
        if not path.is_file():
            fail(f"missing Android workflow: {relative}")
        content = path.read_text(encoding="utf-8")
        if GRADLE_SETUP not in content or WRAPPER_COMMAND not in content:
            fail(f"{relative} must set up Gradle from the committed Wrapper and invoke ./gradlew")
        if ANDROID_SDK not in content:
            fail(f"{relative} must install Android SDK 36")
        if ROOM_PREFLIGHT not in content:
            fail(f"{relative} must validate Room schemas before Gradle/KSP")
        if "gradle-version:" in content or re.search(r"(?m)^\s*run:\s*gradle(?:\s|$)", content):
            fail(f"{relative} must not install or invoke a separate system Gradle version")

    settings = (ROOT / "settings.gradle").read_text(encoding="utf-8")
    mirror = "https://maven-central.storage-download.googleapis.com/maven2"
    if mirror not in settings or settings.index(mirror) > settings.index("mavenCentral()"):
        fail("Gradle dependency resolution must prefer the resilient Maven Central mirror")

    app_build = (ROOT / "app/build.gradle").read_text(encoding="utf-8")
    if "robolectric.dependency.repo.url" not in app_build or mirror not in app_build:
        fail("Robolectric runtime downloads must use the same Maven Central mirror as Gradle")

    for relative in LEGACY_WORKFLOWS:
        content = (ROOT / relative).read_text(encoding="utf-8")
        for script in LEGACY_SCRIPTS:
            if script not in content:
                fail(f"{relative} must use shared legacy regression command: {script}")

    cleanup = (ROOT / ".github/workflows/delete-merged-topic-branch.yml").read_text(encoding="utf-8")
    required_cleanup_guards = (
        "push:\n    branches: [main]",
        "github.event_name == 'push' || github.event_name == 'workflow_dispatch'",
        "branch.name === 'main' || branch.protected || openHeads.has(branch.name)",
        "comparison.data.ahead_by !== 0 && hasUniqueDiff",
        "comparison.data.files.length > 0",
        "ref: `heads/${branch.name}`",
    )
    for guard in required_cleanup_guards:
        if guard not in cleanup:
            fail(f"safe branch cleanup workflow is missing required guard: {guard}")

    print("OK: Android toolchain, shared regression tests and safe main-push branch cleanup are consistent")


if __name__ == "__main__":
    main()
