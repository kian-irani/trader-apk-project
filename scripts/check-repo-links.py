#!/usr/bin/env python3
"""Check local file links, Markdown anchors, and optional live external URLs."""
from __future__ import annotations

import argparse
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path
import re
import subprocess
import sys
from urllib.error import HTTPError, URLError
from urllib.parse import unquote, urlsplit
from urllib.request import Request, urlopen

ROOT = Path(__file__).resolve().parents[1]
MD_LINK = re.compile(r"!?(?:\[[^\]]*\])\(([^)]+)\)")
HTML_ATTR = re.compile(r'(?:src|href|srcset)="([^"]+)"')
CODE_FENCE = re.compile(r"(?ms)^\s*\x60\x60\x60.*?^\s*\x60\x60\x60")
HEADING = re.compile(r"^(#{1,6})\s+(.+?)\s*#*\s*$", re.MULTILINE)
errors: list[str] = []
warnings: list[str] = []
checked_local = 0


def tracked_files() -> list[str]:
    try:
        tracked = subprocess.check_output(["git", "ls-files"], cwd=ROOT, text=True).splitlines()
    except (subprocess.CalledProcessError, FileNotFoundError):
        tracked = [p.relative_to(ROOT).as_posix() for p in ROOT.rglob("*") if p.is_file()]
    extensions = {".md", ".markdown", ".html", ".htm", ".xml", ".webmanifest"}
    return sorted(
        path for path in tracked
        if Path(path).suffix.lower() in extensions
        and not path.startswith((".git/", "build/", ".gradle/", "docs/archive/legacy-web/"))
    )


def markdown_anchors(path: Path) -> set[str]:
    text = CODE_FENCE.sub("", path.read_text(encoding="utf-8", errors="replace"))
    anchors = {
        unquote(value)
        for value in re.findall(r'\b(?:id|name)=["\']([^"\']+)["\']', text, flags=re.IGNORECASE)
    }
    seen: dict[str, int] = {}
    for match in HEADING.finditer(text):
        title = match.group(2)
        title = re.sub(r"\[([^\]]+)\]\([^)]+\)", r"\1", title)
        title = re.sub(r"<[^>]+>", "", title)
        title = title.replace(chr(96), "").replace("*", "").replace("_", "")
        slug = re.sub(r"[^\w\- ]", "", title.lower(), flags=re.UNICODE)
        slug = re.sub(r"\s+", "-", slug.strip())
        if not slug:
            continue
        count = seen.get(slug, 0)
        anchors.add(slug if count == 0 else f"{slug}-{count}")
        seen[slug] = count + 1
    return anchors


def check_target(source: Path, target: str) -> None:
    global checked_local
    target = target.strip().split()[0].strip("<>")
    if not target or target.startswith(("mailto:", "tel:", "data:", "javascript:")):
        return
    parsed = urlsplit(target)
    if parsed.scheme in {"http", "https"} or target.startswith("//"):
        return
    raw_path = unquote(parsed.path)
    fragment = unquote(parsed.fragment)
    if raw_path.startswith("/"):
        resolved = ROOT / raw_path.lstrip("/")
    elif raw_path:
        resolved = source.parent / raw_path
    else:
        resolved = source
    checked_local += 1
    if not resolved.exists():
        errors.append(f"{source.relative_to(ROOT)}: missing local target {target}")
        return
    if fragment and resolved.is_file() and resolved.suffix.lower() in {".md", ".markdown", ".html", ".htm"}:
        known = markdown_anchors(resolved)
        if fragment not in known:
            errors.append(f"{source.relative_to(ROOT)}: missing anchor #{fragment} in {resolved.relative_to(ROOT)}")


def extract_external_urls(content: str) -> set[str]:
    text = CODE_FENCE.sub("", content)
    urls: set[str] = set()
    for target in MD_LINK.findall(text):
        value = target.strip().split()[0].strip("<>")
        parsed = urlsplit(value)
        if parsed.scheme in {"http", "https"} and parsed.netloc:
            urls.add(value.rstrip(".,;"))
    for value in HTML_ATTR.findall(text):
        for candidate in value.split(","):
            url = candidate.strip().split()[0]
            parsed = urlsplit(url)
            if parsed.scheme in {"http", "https"} and parsed.netloc:
                urls.add(url.rstrip(".,;"))
    return urls


def check_external_url(url: str) -> tuple[str, str | None, str | None]:
    headers = {"User-Agent": "TraderAPK-Documentation-Link-Checker/1.0"}
    for method in ("HEAD", "GET"):
        request = Request(url, headers=headers, method=method)
        try:
            with urlopen(request, timeout=10) as response:
                status = response.status
                if 200 <= status < 400:
                    return url, None, None
                if status in {403, 405, 429}:
                    continue
                if status in {404, 410}:
                    return url, f"HTTP {status}", None
                return url, None, f"HTTP {status} (not treated as a confirmed dead link)"
        except HTTPError as exc:
            if exc.code in {403, 405, 429}:
                continue
            if exc.code in {404, 410}:
                return url, f"HTTP {exc.code}", None
            return url, None, f"HTTP {exc.code} (not treated as a confirmed dead link)"
        except (URLError, TimeoutError, OSError) as exc:
            return url, None, f"network check unavailable: {exc}"
    return url, None, "server denied automated HEAD/GET checks"


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--external", action="store_true", help="check external HTTP(S) links; requires network access")
    args = parser.parse_args()

    files = tracked_files()
    external_urls: set[str] = set()
    for name in files:
        source = ROOT / name
        if not source.is_file():
            errors.append(f"{name}: file missing")
            continue
        content = source.read_text(encoding="utf-8", errors="replace")
        text = CODE_FENCE.sub("", content)
        for target in MD_LINK.findall(text):
            check_target(source, target)
        for value in HTML_ATTR.findall(text):
            for candidate in value.split(","):
                check_target(source, candidate)
        if args.external:
            external_urls.update(extract_external_urls(content))

    if args.external and external_urls:
        with ThreadPoolExecutor(max_workers=8) as pool:
            futures = [pool.submit(check_external_url, url) for url in sorted(external_urls)]
            for future in as_completed(futures):
                url, dead, warning = future.result()
                if dead:
                    errors.append(f"dead external link: {url} ({dead})")
                elif warning:
                    warnings.append(f"external link not verifiable: {url} ({warning})")

    if warnings:
        print("\n".join(f"WARNING: {message}" for message in sorted(warnings)))
    if errors:
        print("\n".join(f"ERROR: {message}" for message in sorted(errors)))
        return 1
    print(f"Checked {len(files)} tracked documents and {checked_local} local targets: all resolve.")
    if args.external:
        print(f"Checked {len(external_urls)} unique external HTTP(S) URLs; no confirmed HTTP 404/410 responses.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
