#!/usr/bin/env python3
"""Fast, offline consistency checks for the bilingual repository showcase."""
from __future__ import annotations

import ast
import hashlib
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parents[1]
ERRORS: list[str] = []


def error(message: str) -> None:
    ERRORS.append(message)


def read(relative: str) -> str:
    path = ROOT / relative
    if not path.is_file():
        error(f"required showcase file is missing: {relative}")
        return ""
    return path.read_text(encoding="utf-8")


def local_path(source: Path, target: str) -> Path | None:
    target = target.strip().strip("<>").split()[0]
    if not target or target.startswith((
        "https://", "http://", "mailto:", "tel:", "data:", "//", "#"
    )):
        return None
    target = unquote(target.split("#", 1)[0].split("?", 1)[0])
    if not target:
        return None
    return ROOT / target.lstrip("/") if target.startswith("/") else source.parent / target


def check_markdown_images(relative: str, content: str) -> set[str]:
    source = ROOT / relative
    images: set[str] = set()
    for alt, target in re.findall(r"!\[([^\]]*)\]\(([^)]+)\)", content):
        if not alt.strip():
            error(f"{relative}: image has empty alt text: {target}")
        path = local_path(source, target)
        if path is not None:
            if not path.is_file():
                error(f"{relative}: image target does not exist: {target}")
            else:
                images.add(path.relative_to(ROOT).as_posix())
    for tag in re.findall(r"<img\b[^>]*>", content, flags=re.IGNORECASE):
        alt_match = re.search(r'\balt\s*=\s*["\']([^"\']*)["\']', tag, flags=re.IGNORECASE)
        src_match = re.search(r'\bsrc\s*=\s*["\']([^"\']+)["\']', tag, flags=re.IGNORECASE)
        if not alt_match or not alt_match.group(1).strip():
            error(f"{relative}: HTML img has missing/empty alt text")
        if src_match:
            path = local_path(source, src_match.group(1))
            if path is not None:
                if not path.is_file():
                    error(f"{relative}: img src does not exist: {src_match.group(1)}")
                else:
                    images.add(path.relative_to(ROOT).as_posix())
    for tag in re.findall(r"<source\b[^>]*>", content, flags=re.IGNORECASE):
        srcset = re.search(r'\bsrcset\s*=\s*["\']([^"\']+)["\']', tag, flags=re.IGNORECASE)
        if not srcset:
            continue
        for candidate in srcset.group(1).split(","):
            target = candidate.strip().split()[0]
            path = local_path(source, target)
            if path is not None and not path.is_file():
                error(f"{relative}: picture source does not exist: {target}")
    return images


def load_artwork_jobs() -> dict[str, tuple[str, int, int]]:
    source_path = ROOT / "scripts/render-artwork.py"
    tree = ast.parse(source_path.read_text(encoding="utf-8"), filename=str(source_path))
    for node in tree.body:
        if isinstance(node, ast.Assign) and any(
            isinstance(target, ast.Name) and target.id == "JOBS" for target in node.targets
        ):
            value = ast.literal_eval(node.value)
            if isinstance(value, dict):
                return value
    error("scripts/render-artwork.py: JOBS mapping not found or not a literal dict")
    return {}


def main() -> int:
    en = read("README.md")
    fa = read("README.fa.md")
    screenshots = read("docs/SCREENSHOTS.md")

    en_images = check_markdown_images("README.md", en)
    fa_images = check_markdown_images("README.fa.md", fa)
    if not en_images or not fa_images:
        error("both bilingual READMEs must include local visual assets")

    # Product claims must match the merged Native implementation and remain bilingual.
    room_source = read("app/src/main/java/ir/trader/journal/data/local/RoomStorage.kt")
    backup_source = read("app/src/main/java/ir/trader/journal/data/backup/FullAppBackupCodec.kt")
    room_match = re.search(r"const val SCHEMA_VERSION\\s*=\\s*(\\d+)", room_source)
    codec_match = re.search(r"const val SCHEMA_VERSION\\s*=\\s*(\\d+)", backup_source)
    if not room_match or not codec_match:
        error("cannot determine current Room schema or backup codec version from source")
        room_version = "unknown"
        codec_version = "unknown"
    else:
        room_version = room_match.group(1)
        codec_version = codec_match.group(1)

    required_en = [
        f"Room schema v{room_version}",
        f"backup codec v{codec_version}",
        "unique full-volume DEAL",
        "source-backed ticket",
        "visible audit",
        "guarded Undo",
        "raw notification text is transient",
        "POSITION_MODIFIED",
        "Review inbox",
    ]
    for phrase in required_en:
        if phrase.lower() not in en.lower():
            error(f"README.md is missing current implementation detail: {phrase}")
    required_fa = [
        f"Room schema v{room_version}",
        f"backup codec v{codec_version}",
        "DEAL خروج کامل",
        "ticket منبع‌دار",
        "audit",
        "Undo",
        "صف Review",
    ]
    for phrase in required_fa:
        if phrase.lower() not in fa.lower():
            error(f"README.fa.md is missing current implementation detail: {phrase}")

    stale_claims = [
        "ticket-based auto-matching remain planned",
        "ticket-based automatic matching are not implemented yet",
        "در نسخه فعلی عمداً غیرفعال است",
        "تطبیق خودکار ticket محور هنوز Planned است",
    ]
    combined = en + "\n" + fa + "\n" + read("scripts/render-artwork.py")
    for phrase in stale_claims:
        if phrase.lower() in combined.lower():
            error(f"stale repository showcase claim remains: {phrase}")

    if "not screenshots captured" not in screenshots.lower() and "not captured" not in screenshots.lower():
        error("docs/SCREENSHOTS.md must explicitly distinguish vector mockups from real device captures")
    if "illustrative vector mockups" not in en.lower() or "پیش‌نمایش‌های برداری" not in fa:
        error("both READMEs must label vector UI previews as illustrative mockups")

    required_assets = {
        "assets/banner.svg", "assets/banner-light.svg", "assets/logo-mark.svg",
        "assets/diagram-architecture.svg", "assets/diagram-how-it-works.svg",
        "assets/feature-planner.svg", "assets/feature-journal.svg",
        "assets/feature-wellness.svg", "assets/feature-privacy.svg",
        "assets/showcase-collage.svg", "docs/screenshots/dashboard-preview.svg",
        "docs/screenshots/trading-preview.svg", "docs/screenshots/settings-preview.svg",
        "docs/screenshots/desktop-preview.svg",
    }
    for asset in sorted(required_assets):
        path = ROOT / asset
        if not path.is_file():
            error(f"required visual source is missing: {asset}")
            continue
        try:
            root = ET.parse(path).getroot()
            if root.tag.rsplit("}", 1)[-1] != "svg":
                error(f"{asset}: root element is not SVG")
        except ET.ParseError as exc:
            error(f"{asset}: invalid SVG/XML: {exc}")

    jobs = load_artwork_jobs()
    outputs: list[str] = []
    for source, job in jobs.items():
        if not (ROOT / source).is_file():
            error(f"artwork export source is missing: {source}")
        if not isinstance(job, tuple) or len(job) != 3:
            error(f"artwork export job is malformed: {source}")
            continue
        output, width, height = job
        outputs.append(output)
        if width <= 0 or height <= 0:
            error(f"artwork export dimensions must be positive: {source}")
    if len(outputs) != len(set(outputs)):
        error("scripts/render-artwork.py maps multiple sources to the same output filename")

    # Keep the showcase source set free from byte-identical duplicate SVGs.
    svg_sources = sorted((ROOT / "assets").glob("*.svg")) + sorted((ROOT / "docs/screenshots").glob("*-preview.svg"))
    digests: dict[str, str] = {}
    for path in svg_sources:
        try:
            digest = hashlib.sha256(path.read_bytes()).hexdigest()
            previous = digests.get(digest)
            if previous:
                error(f"duplicate SVG artwork content: {previous} and {path.relative_to(ROOT)}")
            else:
                digests[digest] = path.relative_to(ROOT).as_posix()
        except OSError as exc:
            error(f"cannot read SVG artwork {path.relative_to(ROOT)}: {exc}")

    if ERRORS:
        print("\n".join(f"ERROR: {message}" for message in ERRORS))
        return 1

    print(
        f"Repository showcase passed: {len(en_images)} English and {len(fa_images)} Persian "
        f"local visuals, {len(required_assets)} required SVG sources, {len(jobs)} reproducible export jobs."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
