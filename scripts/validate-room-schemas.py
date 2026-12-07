#!/usr/bin/env python3
"""Validate checked-in Room snapshots and enforce complete schema-version coverage.

Room schema JSON is generated output. Never hand-edit it; regenerate with the
Room compiler/Gradle plugin and review every resulting schema diff.
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCHEMA_ROOT = ROOT / "app" / "schemas"
DATABASE_SOURCE = ROOT / "app" / "src" / "main" / "java" / "ir" / "trader" / "journal" / "data" / "local" / "RoomStorage.kt"


def fail(path: Path, message: str) -> None:
    print(f"ERROR: {path.relative_to(ROOT)}: {message}", file=sys.stderr)
    raise SystemExit(1)


def validate(path: Path) -> int:
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, UnicodeError, json.JSONDecodeError) as exc:
        fail(path, f"invalid JSON ({exc}); regenerate the Room schema, do not edit it manually")
    if not isinstance(data, dict) or data.get("formatVersion") != 1:
        fail(path, "expected Room formatVersion 1 object")
    database = data.get("database")
    if not isinstance(database, dict) or not isinstance(database.get("version"), int):
        fail(path, "missing database.version")
    version = database["version"]
    if path.stem != str(version):
        fail(path, f"filename version {path.stem!r} does not match database.version {version}")
    entities = database.get("entities")
    if not isinstance(entities, list):
        fail(path, "database.entities must be an array")
    seen_tables: set[str] = set()
    for index, entity in enumerate(entities):
        where = f"database.entities[{index}]"
        if not isinstance(entity, dict):
            fail(path, f"{where} must be an object")
        table = entity.get("tableName")
        if not isinstance(table, str) or not table:
            fail(path, f"{where}.tableName is missing")
        if table in seen_tables:
            fail(path, f"duplicate tableName {table!r}")
        seen_tables.add(table)
        fields = entity.get("fields")
        if not isinstance(fields, list) or not fields:
            fail(path, f"{where}.fields must be a non-empty array")
        for field_index, field in enumerate(fields):
            if not isinstance(field, dict):
                fail(path, f"{where}.fields[{field_index}] must be an object")
            for required in ("fieldPath", "columnName", "affinity"):
                if not isinstance(field.get(required), str) or not field[required]:
                    fail(path, f"{where}.fields[{field_index}].{required} is missing")
        primary_key = entity.get("primaryKey")
        if not isinstance(primary_key, dict) or not isinstance(primary_key.get("columnNames"), list) or not primary_key["columnNames"]:
            fail(path, f"{where}.primaryKey.columnNames is missing")
        for collection in ("indices", "foreignKeys"):
            if collection in entity and not isinstance(entity[collection], list):
                fail(path, f"{where}.{collection} must be an array")
    if not isinstance(database.get("setupQueries"), list):
        fail(path, "database.setupQueries must be an array")
    print(f"OK: {path.relative_to(ROOT)} (Room v{version}, {len(entities)} entities)")
    return version


def main() -> None:
    if not DATABASE_SOURCE.is_file():
        fail(DATABASE_SOURCE, "Room database source is missing")
    source = DATABASE_SOURCE.read_text(encoding="utf-8")
    version_match = re.search(r"const\${token}+val\${token}+SCHEMA_VERSION\${token}*=\${token}*(\${token}+)", source)
    if not version_match:
        fail(DATABASE_SOURCE, "could not determine TraderDatabase.SCHEMA_VERSION")
    current_version = int(version_match.group(1))
    if not re.search(r"exportSchema\${token}*=\${token}*true", source):
        fail(DATABASE_SOURCE, "Room exportSchema must remain enabled")
    if not SCHEMA_ROOT.is_dir():
        fail(SCHEMA_ROOT, "schema directory does not exist")
    snapshots = sorted(SCHEMA_ROOT.glob("*/*.json"))
    if not snapshots:
        fail(SCHEMA_ROOT, "no versioned Room schema JSON snapshots found")
    versions = [validate(snapshot) for snapshot in snapshots]
    if len(versions) != len(set(versions)):
        fail(SCHEMA_ROOT, "duplicate Room schema versions found")
    expected = set(range(1, current_version + 1))
    actual = set(versions)
    missing = sorted(expected - actual)
    unexpected = sorted(actual - expected)
    if missing:
        fail(SCHEMA_ROOT, f"missing checked-in schema snapshots for versions: {missing}; run :app:exportRoomSchema and commit generated JSON")
    if unexpected:
        fail(SCHEMA_ROOT, f"snapshot versions exceed current database version {current_version}: {unexpected}")
    print(f"OK: complete Room schema history 1..{current_version}")


if __name__ == "__main__":
    main()
