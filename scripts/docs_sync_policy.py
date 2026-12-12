#!/usr/bin/env python3
"""Small, deterministic policy helpers for the local documentation gate."""
from __future__ import annotations

import re
from collections.abc import Mapping

ROOM_VERSION_SOURCE = re.compile(r"const\s+val\s+SCHEMA_VERSION\s*=\s*(\d+)")
BACKUP_VERSION_SOURCE = ROOM_VERSION_SOURCE
ROOM_VERSION_DOC = re.compile(r"\bRoom\s+schema(?:\s+فعلی)?\s+v?(\d+)\b", re.IGNORECASE)
BACKUP_VERSION_DOC = re.compile(r"\b(?:full-app\s+)?backup\s+codec\s+v?(\d+)\b", re.IGNORECASE)
OFFLINE_FIRST_PATTERN = re.compile(r"offline[- /]?first|offline/local-first|آفلاین", re.IGNORECASE)


def _source_version(source: str, pattern: re.Pattern[str], label: str) -> tuple[int | None, str | None]:
    matches = pattern.findall(source)
    if len(matches) != 1:
        return None, f"expected exactly one {label} constant; found {len(matches)}"
    return int(matches[0]), None


def _documented_versions(document: str, pattern: re.Pattern[str]) -> set[int]:
    return {int(value) for value in pattern.findall(document)}


def schema_version_errors(
    room_source: str,
    backup_source: str,
    documents: Mapping[str, str],
) -> list[str]:
    errors: list[str] = []
    room_version, room_error = _source_version(room_source, ROOM_VERSION_SOURCE, "Room schema version")
    backup_version, backup_error = _source_version(
        backup_source, BACKUP_VERSION_SOURCE, "full-app backup codec version"
    )
    if room_error:
        errors.append(f"RoomStorage.kt: {room_error}")
    if backup_error:
        errors.append(f"FullAppBackupCodec.kt: {backup_error}")

    for path, document in documents.items():
        room_versions = _documented_versions(document, ROOM_VERSION_DOC)
        backup_versions = _documented_versions(document, BACKUP_VERSION_DOC)
        if len(room_versions) != 1:
            errors.append(f"{path}: expected one current Room schema version; found {sorted(room_versions)}")
        elif room_version is not None and room_versions != {room_version}:
            errors.append(f"{path}: Room schema {sorted(room_versions)} differs from source version {room_version}")
        if len(backup_versions) != 1:
            errors.append(f"{path}: expected one current full-app backup codec version; found {sorted(backup_versions)}")
        elif backup_version is not None and backup_versions != {backup_version}:
            errors.append(f"{path}: backup codec {sorted(backup_versions)} differs from source version {backup_version}")
    return errors


def milestone_table_errors(document: str) -> list[str]:
    """Require one canonical three-column milestone table with normalized states."""
    lines = document.splitlines()
    headers = [
        index for index, line in enumerate(lines)
        if line.strip().startswith("|")
        and len([cell.strip() for cell in line.strip().strip("|").split("|")]) == 3
        and [cell.strip() for cell in line.strip().strip("|").split("|")][0] == "شناسه"
    ]
    if len(headers) != 1:
        return ["docs/STATUS.md: expected exactly one three-column milestone table headed by شناسه"]

    index = headers[0]
    cells = [cell.strip() for cell in lines[index].strip().strip("|").split("|")]
    if cells[1] != "وضعیت نرمال‌شده":
        return ["docs/STATUS.md: milestone table second column must be وضعیت نرمال‌شده"]
    if index + 1 >= len(lines):
        return ["docs/STATUS.md: milestone table is missing its separator row"]

    separator = [cell.strip() for cell in lines[index + 1].strip().strip("|").split("|")]
    if len(separator) != 3 or not all(re.fullmatch(r":?-{3,}:?", cell) for cell in separator):
        return ["docs/STATUS.md: milestone table separator must contain three Markdown divider cells"]

    rows = []
    for line in lines[index + 2:]:
        if not line.strip().startswith("|"):
            if rows:
                break
            continue
        row = [cell.strip() for cell in line.strip().strip("|").split("|")]
        if len(row) != 3:
            return ["docs/STATUS.md: every milestone row must contain exactly three cells"]
        if not row[0] or not row[2]:
            return ["docs/STATUS.md: milestone identifier and remaining-output cells cannot be empty"]
        if row[1] not in {"Implemented", "Partial", "Blocked"}:
            return [f"docs/STATUS.md: unsupported normalized milestone state {row[1]!r}"]
        rows.append(row)

    if not rows:
        return ["docs/STATUS.md: milestone table must contain at least one milestone row"]
    identifiers = [row[0] for row in rows]
    if len(identifiers) != len(set(identifiers)):
        return ["docs/STATUS.md: milestone identifiers must be unique"]
    return []


def offline_first_errors(documents: Mapping[str, str]) -> list[str]:
    return [
        f"{path}: offline-first product boundary is not documented"
        for path, document in documents.items()
        if not OFFLINE_FIRST_PATTERN.search(document)
    ]
