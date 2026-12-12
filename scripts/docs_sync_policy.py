#!/usr/bin/env python3
"""Pure policy helpers for the fast, local documentation synchronization gate."""
from __future__ import annotations

import re
from collections.abc import Mapping

ROOM_VERSION_SOURCE = re.compile(r"const\s+val\s+SCHEMA_VERSION\s*=\s*(\d+)")
BACKUP_VERSION_SOURCE = ROOM_VERSION_SOURCE
ROOM_VERSION_DOC = re.compile(r"\bRoom\s+schema(?:\s+فعلی)?\s+v?(\d+)\b", re.IGNORECASE)
BACKUP_VERSION_DOC = re.compile(r"\b(?:full-app\s+)?backup\s+codec\s+v?(\d+)\b", re.IGNORECASE)
WALLET_PATTERN = re.compile(r"\bT[A-Za-z0-9]{33}\b")


def _constant_version(source: str, pattern: re.Pattern[str], label: str) -> tuple[int | None, str | None]:
    matches = pattern.findall(source)
    if len(matches) != 1:
        return None, f"expected exactly one {label} constant; found {len(matches)}"
    return int(matches[0]), None


def documented_versions(document: str, pattern: re.Pattern[str]) -> set[int]:
    return {int(value) for value in pattern.findall(document)}


def schema_version_errors(
    room_source: str,
    backup_source: str,
    documents: Mapping[str, str],
) -> list[str]:
    errors: list[str] = []
    room_version, room_error = _constant_version(room_source, ROOM_VERSION_SOURCE, "Room schema version")
    backup_version, backup_error = _constant_version(backup_source, BACKUP_VERSION_SOURCE, "full-app backup codec version")
    if room_error:
        errors.append(f"RoomStorage.kt: {room_error}")
    if backup_error:
        errors.append(f"FullAppBackupCodec.kt: {backup_error}")
    for path, document in documents.items():
        room_versions = documented_versions(document, ROOM_VERSION_DOC)
        backup_versions = documented_versions(document, BACKUP_VERSION_DOC)
        if len(room_versions) != 1:
            errors.append(f"{path}: expected one current Room schema version; found {sorted(room_versions)}")
        elif room_version is not None and room_versions != {room_version}:
            errors.append(f"{path}: Room schema {sorted(room_versions)} differs from source version {room_version}")
        if len(backup_versions) != 1:
            errors.append(f"{path}: expected one current full-app backup codec version; found {sorted(backup_versions)}")
        elif backup_version is not None and backup_versions != {backup_version}:
            errors.append(f"{path}: backup codec {sorted(backup_versions)} differs from source version {backup_version}")
    return errors


def milestone_ids(document: str) -> set[str]:
    found: set[str] = set()
    for line in document.splitlines():
        if not line.startswith("|"):
            continue
        cells = [cell.strip() for cell in line.strip().strip("|").split("|")]
        if len(cells) < 3:
            continue
        first = cells[0]
        for match in re.finditer(r"UX-(\d{2})\s*[.…]{1,3}\s*UX-(\d{2})", first):
            start, end = int(match.group(1)), int(match.group(2))
            found.update(f"UX-{number:02d}" for number in range(start, end + 1))
        found.update(re.findall(r"NATIVE-\d+(?:\.\d+)?", first))
        found.update(re.findall(r"UX-\d{2}", first))
    return found


def all_milestone_ids(document: str) -> set[str]:
    found = set(re.findall(r"\b(?:NATIVE-\d+(?:\.\d+)?|UX-\d{2})\b", document))
    for match in re.finditer(r"UX-(\d{2})\s*[.…]{1,3}\s*UX-(\d{2})", document):
        start, end = int(match.group(1)), int(match.group(2))
        found.update(f"UX-{number:02d}" for number in range(start, end + 1))
    return found


def classify_milestone_state(value: str) -> str:
    text = value.casefold()
    if any(word in text for word in ("blocked", "مسدود")):
        return "blocked"
    if any(word in text for word in (
        "implemented", "integrated", "merged", "done",
        "پیاده‌سازی شده", "ادغام شد", "انجام شده",
    )):
        return "implemented"
    if any(word in text for word in (
        "partial", "in progress", "incomplete", "remain", "open",
        "removed", "verified", "ناقص", "باز", "در حال",
    )):
        return "partial"
    return "unknown"


def table_milestone_states(document: str, state_column: int = 2) -> dict[str, str]:
    states: dict[str, str] = {}
    for line in document.splitlines():
        if not line.startswith("|"):
            continue
        cells = [cell.strip() for cell in line.strip().strip("|").split("|")]
        if len(cells) < 3 or len(cells) <= state_column:
            continue
        first, state = cells[0], cells[state_column]
        ids = set(re.findall(r"NATIVE-\d+(?:\.\d+)?|UX-\d{2}", first))
        for match in re.finditer(r"UX-(\d{2})\s*[.…]{1,3}\s*UX-(\d{2})", first):
            start, end = int(match.group(1)), int(match.group(2))
            ids.update(f"UX-{number:02d}" for number in range(start, end + 1))
        for milestone in ids:
            states[milestone] = classify_milestone_state(state)
    return states


def donation_wallets(document: str) -> list[str]:
    return sorted(set(WALLET_PATTERN.findall(document)))


def donation_wallet_errors(documents: Mapping[str, str]) -> list[str]:
    if not documents:
        return ["no public donation documents were provided"]
    wallets = {path: donation_wallets(document) for path, document in documents.items()}
    reference_path = next(iter(wallets))
    reference = wallets[reference_path]
    if not reference:
        return [f"{reference_path}: donation wallet address is missing"]
    errors: list[str] = []
    for path, addresses in wallets.items():
        if not addresses:
            errors.append(f"{path}: donation wallet address is missing")
        elif addresses != reference:
            errors.append(f"{path}: donation wallet address differs from {reference_path}")
    return errors
