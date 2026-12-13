"""Shared policy for rejecting Persian UI string literals in Kotlin source."""
from __future__ import annotations

import re
import xml.etree.ElementTree as ET
from pathlib import Path

PERSIAN_ARABIC = re.compile(r"[\u0600-\u06FF]")

def _decode_kotlin_escapes(value: str) -> str:
    """Decode Kotlin's simple escapes and Unicode escapes for literal inspection."""
    decoded: list[str] = []
    index = 0
    simple = {
        "t": "\t",
        "b": "\b",
        "n": "\n",
        "r": "\r",
        "'": "'",
        '"': '"',
        "\\": "\\",
        "$": "$",
    }
    while index < len(value):
        char = value[index]
        if char != "\\" or index + 1 >= len(value):
            decoded.append(char)
            index += 1
            continue
        escaped = value[index + 1]
        if escaped == "u":
            end = index + 2
            while end < len(value) and value[end] == "u":
                end += 1
            digits = value[end:end + 4]
            if len(digits) == 4 and all(c in "0123456789abcdefABCDEF" for c in digits):
                decoded.append(chr(int(digits, 16)))
                index = end + 4
                continue
        decoded.append(simple.get(escaped, escaped))
        index += 2
    return "".join(decoded)


def kotlin_persian_string_lines(source: str) -> list[tuple[int, int]]:
    """Return (opening_line, Persian_character_count) for Kotlin string literals.

    Comments and character literals are ignored. Both quoted and triple-quoted
    strings are inspected; Unicode escape sequences are decoded before checking.
    """
    violations: list[tuple[int, int]] = []
    index = 0
    line = 1
    size = len(source)

    while index < size:
        if source.startswith("//", index):
            newline = source.find("\n", index)
            if newline < 0:
                break
            index = newline + 1
            line += 1
            continue

        if source.startswith("/*", index):
            depth = 1
            index += 2
            while index < size and depth:
                if source.startswith("/*", index):
                    depth += 1
                    index += 2
                elif source.startswith("*/", index):
                    depth -= 1
                    index += 2
                else:
                    if source[index] == "\n":
                        line += 1
                    index += 1
            continue

        if source[index] == "'":
            index += 1
            while index < size:
                if source[index] == "\\":
                    if index + 1 < size and source[index + 1] == "\n":
                        line += 1
                    index += 2
                elif source[index] == "'":
                    index += 1
                    break
                else:
                    if source[index] == "\n":
                        line += 1
                    index += 1
            continue

        if source[index] != '"':
            if source[index] == "\n":
                line += 1
            index += 1
            continue

        opening_line = line
        raw = source.startswith('"""', index)
        delimiter = '"""' if raw else '"'
        index += len(delimiter)
        value_start = index
        while index < size:
            if raw:
                if source.startswith(delimiter, index):
                    break
            elif source[index] == "\\":
                    if index + 1 < size and source[index + 1] == "\n":
                        line += 1
                index += 2
                continue
            elif source[index] == '"':
                break
            if source[index] == "\n":
                line += 1
            index += 1

        literal = source[value_start:index]
        inspected = literal if raw else _decode_kotlin_escapes(literal)
        matches = PERSIAN_ARABIC.findall(inspected)
        if matches:
            violations.append((opening_line, len(matches)))

        if index < size:
            if source.startswith(delimiter, index):
                index += len(delimiter)
            else:
                index += 1

    return violations


def resource_key_errors(english_path: Path, persian_path: Path) -> list[str]:
    """Ensure Android default-English and Persian resources declare the same keys."""
    errors: list[str] = []

    def read_names(path: Path) -> set[str]:
        try:
            root = ET.parse(path).getroot()
        except (OSError, ET.ParseError) as error:
            errors.append(f"cannot parse {path}: {error}")
            return set()
        names: list[str] = []
        for child in list(root):
            if child.tag in {"string", "plurals", "string-array", "integer-array"}:
                name = child.attrib.get("name")
                if name:
                    names.append(name)
        duplicates = sorted({name for name in names if names.count(name) > 1})
        if duplicates:
            errors.append(f"duplicate resource keys in {path}: {', '.join(duplicates)}")
        return set(names)

    english = read_names(english_path)
    persian = read_names(persian_path)
    missing_persian = sorted(english - persian)
    missing_english = sorted(persian - english)
    if missing_persian:
        errors.append(f"Persian resources missing English keys: {', '.join(missing_persian)}")
    if missing_english:
        errors.append(f"English resources missing Persian keys: {', '.join(missing_english)}")
    return errors
