#!/usr/bin/env python3
"""Enforce the Native app's minimum package dependency boundaries."""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_ROOT = ROOT / "app/src/main/java/ir/trader/journal"
RULES = (
    (
        JAVA_ROOT / "domain",
        re.compile(
            r"^\s*import\s+(?:android\.|androidx\.|"
            r"ir\.trader\.journal\.(?:data|ui)\.)"
        ),
        "domain must remain platform/UI/data independent",
    ),
    (
        JAVA_ROOT / "data",
        re.compile(r"^\s*import\s+ir\.trader\.journal\.ui\."),
        "data must not depend on presentation/UI",
    ),
    (
        JAVA_ROOT / "ui",
        re.compile(
            r"^\s*import\s+ir\.trader\.journal\.data\."
            r"(?:local|repository|backup)\."
        ),
        "UI must not access persistence/repository/backup internals directly",
    ),
)


def fail(message: str) -> None:
    print(f"ERROR: {message}", file=sys.stderr)
    raise SystemExit(1)


def main() -> None:
    for source_root, forbidden_import, boundary in RULES:
        if not source_root.is_dir():
            fail(f"missing expected Native source package: {source_root.relative_to(ROOT)}")
        for path in sorted(source_root.rglob("*.kt")):
            for line_number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
                if forbidden_import.search(line):
                    fail(
                        f"{path.relative_to(ROOT)}:{line_number}: {boundary}; "
                        f"found {line.strip()}"
                    )
    print("OK: Native domain/data/UI package dependency boundaries")


if __name__ == "__main__":
    main()
