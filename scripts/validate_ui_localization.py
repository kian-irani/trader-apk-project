#!/usr/bin/env python3
"""Incremental guard against hard-coded Persian text in Compose UI Kotlin files."""
from __future__ import annotations

import argparse
import sys
from pathlib import Path

from ui_localization_policy import kotlin_persian_string_lines, resource_key_errors

ROOT = Path(__file__).resolve().parents[1]
UI_ROOT = ROOT / "app/src/main/java/ir/trader/journal/ui"


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--paths",
        nargs="*",
        default=None,
        help="Kotlin files relative to the Native UI source root. Without this flag, scan the complete UI tree.",
    )
    args = parser.parse_args()

    if args.paths is None:
        files = sorted(UI_ROOT.rglob("*.kt"))
    else:
        files = []
        for relative in args.paths:
            candidate = (UI_ROOT / relative).resolve()
            if UI_ROOT.resolve() not in candidate.parents:
                print(f"ERROR: path escapes Native UI source root: {relative}", file=sys.stderr)
                return 1
            if not candidate.is_file():
                print(f"ERROR: requested UI source does not exist: {relative}", file=sys.stderr)
                return 1
            if candidate.suffix != ".kt":
                print(f"ERROR: requested UI source is not Kotlin: {relative}", file=sys.stderr)
                return 1
            files.append(candidate)

    errors: list[str] = []
    for source in files:
        try:
            content = source.read_text(encoding="utf-8")
        except OSError as error:
            errors.append(f"cannot read {source.relative_to(ROOT)}: {error}")
            continue
        for line, count in kotlin_persian_string_lines(content):
            errors.append(
                f"{source.relative_to(ROOT)}:{line}: {count} Persian/Arabic character(s) "
                "inside a Kotlin string literal; move the text to values/strings.xml and values-fa/strings.xml"
            )

    errors.extend(resource_key_errors(
        ROOT / "app/src/main/res/values/strings.xml",
        ROOT / "app/src/main/res/values-fa/strings.xml",
    ))

    if errors:
        print("\n".join(f"ERROR: {error}" for error in errors), file=sys.stderr)
        return 1

    scope = "complete UI tree" if args.paths is None else ", ".join(args.paths)
    print(f"OK: Kotlin UI localization guard passed ({scope}); English/Persian resource keys are paired.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
