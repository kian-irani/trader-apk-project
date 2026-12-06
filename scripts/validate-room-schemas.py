#!/usr/bin/env python3
"""Validate checked-in Room schema snapshots before KSP/Gradle runs.

Room schema JSON is generated output. Never hand-edit it; regenerate it with
the Room compiler and review the resulting schema diff.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCHEMA_ROOT = ROOT / "app" / "schemas"

def fail(path: Path, message: str) -> None:
    print(f"ERROR: {path.relative_to(ROOT)}: {message}", file=sys.stderr)
    raise SystemExit(1)

def validate(path: Path) -> None:
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, UnicodeError, json.JSONDecodeError) as exc:
        fail(path, f"invalid JSON ({exc}); regenerate the Room schema, do not edit it manually")
    if not isinstance(data, dict) or data.get("formatVersion") != 1:
        fail(path, "expected Room formatVersion 1 object")
    database = data.get("database")
    if not isinstance(database, dict) or not isinstance(database.get("version"), int):
        fail(path, "missing database.version")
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
    print(f"OK: {path.relative_to(ROOT)} (Room v{database['version']}, {len(entities)} entities)")

def main() -> None:
    if not SCHEMA_ROOT.is_dir():
        fail(SCHEMA_ROOT, "schema directory does not exist")
    snapshots = sorted(SCHEMA_ROOT.glob("*/*.json"))
    if not snapshots:
        fail(SCHEMA_ROOT, "no versioned Room schema JSON snapshots found")
    for snapshot in snapshots:
        validate(snapshot)

if __name__ == "__main__":
    main()
