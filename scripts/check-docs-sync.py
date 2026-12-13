#!/usr/bin/env python3
"""Validate only the canonical documentation rules in OPERATING_MANUAL section 4."""
from __future__ import annotations

import subprocess
import sys
from pathlib import Path

from docs_sync_policy import (
    milestone_table_errors,
    offline_first_errors,
    schema_version_errors,
)

ROOT = Path(__file__).resolve().parents[1]
errors: list[str] = []


def read(path: str) -> str:
    file = ROOT / path
    if not file.is_file():
        errors.append(f"required file missing: {path}")
        return ""
    return file.read_text(encoding="utf-8")


readme = read("README.md")
readme_fa = read("README.fa.md")
features = read("docs/FEATURES.md")
status = read("docs/STATUS.md")
room_source = read("app/src/main/java/ir/trader/journal/data/local/RoomStorage.kt")
backup_source = read("app/src/main/java/ir/trader/journal/data/backup/FullAppBackupCodec.kt")

# Current versions must agree with the source in both READMEs, FEATURES and STATUS.
schema_documents = {
    "README.md": readme,
    "README.fa.md": readme_fa,
    "docs/FEATURES.md": features,
    "docs/STATUS.md": status,
}
errors.extend(schema_version_errors(room_source, backup_source, schema_documents))

# The living product documents must declare the offline-first boundary.
offline_documents = {
    "README.md": readme,
    "README.fa.md": readme_fa,
    "docs/FEATURES.md": features,
    "docs/STATUS.md": status,
}
errors.extend(offline_first_errors(offline_documents))

# STATUS owns one canonical, machine-readable milestone table.
errors.extend(milestone_table_errors(status))

# Always validate local links; there is no bypass or silent skip in the Fast Gate.
link_check = subprocess.run(
    [sys.executable, str(ROOT / "scripts/check-repo-links.py")],
    cwd=ROOT,
    text=True,
    capture_output=True,
)
if link_check.returncode:
    details = (link_check.stdout + link_check.stderr).strip()
    errors.append("relative link validation failed: " + (details or "check-repo-links.py failed"))

# Validate the bilingual repository showcase and reproducible visual inputs.
showcase_check = subprocess.run(
    [sys.executable, str(ROOT / "scripts/test-repo-showcase.py")],
    cwd=ROOT,
    text=True,
    capture_output=True,
)
if showcase_check.returncode:
    details = (showcase_check.stdout + showcase_check.stderr).strip()
    errors.append("repository showcase validation failed: " + (details or "test-repo-showcase.py failed"))

if errors:
    print("\n".join(f"ERROR: {item}" for item in errors))
    sys.exit(1)

print("Documentation sync passed: schema versions, milestone table, offline-first boundary and local links are consistent.")
