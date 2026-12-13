#!/usr/bin/env python3
"""Verify two independent artwork exports are byte-for-byte identical."""
from __future__ import annotations

import hashlib
import sys
from pathlib import Path


def hashes(directory: Path) -> dict[str, str]:
    if not directory.is_dir():
        raise SystemExit(f"Missing artwork export directory: {directory}")
    return {
        path.name: hashlib.sha256(path.read_bytes()).hexdigest()
        for path in sorted(directory.glob("*.png"))
        if path.is_file()
    }


def main() -> int:
    if len(sys.argv) != 3:
        raise SystemExit("usage: verify-artwork-reproducible.py FIRST_DIR SECOND_DIR")
    first_dir, second_dir = map(Path, sys.argv[1:])
    first = hashes(first_dir)
    second = hashes(second_dir)
    if not first:
        raise SystemExit(f"No PNG outputs found in {first_dir}")
    if first.keys() != second.keys():
        missing_second = sorted(first.keys() - second.keys())
        missing_first = sorted(second.keys() - first.keys())
        raise SystemExit(f"Artwork output set differs; missing second={missing_second}, missing first={missing_first}")
    differences = [name for name in first if first[name] != second[name]]
    if differences:
        raise SystemExit(f"Non-reproducible artwork output(s): {differences}")
    print(f"Verified {len(first)} PNG files are byte-for-byte reproducible.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
