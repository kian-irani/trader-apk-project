#!/usr/bin/env python3
"""Check repository-local links in every tracked Markdown/HTML/XML document."""
from pathlib import Path
import re
import subprocess
import sys
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parents[1]
MD_LINK = re.compile(r"!?(?:\[[^\]]*\])\(([^)]+)\)")
HTML_ATTR = re.compile(r'(?:src|href|srcset)="([^"]+)"')
CODE_FENCE = re.compile(r"(?ms)^\s*```.*?^\s*```")
errors = []
checked = 0

try:
    tracked = subprocess.check_output(
        ["git", "ls-files"], cwd=ROOT, text=True
    ).splitlines()
except (subprocess.CalledProcessError, FileNotFoundError):
    tracked = [
        p.relative_to(ROOT).as_posix()
        for p in ROOT.rglob("*")
        if p.is_file()
    ]

extensions = {".md", ".markdown", ".html", ".htm", ".xml", ".webmanifest"}
FILES = sorted(
    path for path in tracked
    if Path(path).suffix.lower() in extensions
    and not path.startswith((".git/", "build/", ".gradle/"))
)

def check_target(source: Path, target: str) -> None:
    global checked
    target = target.strip().split()[0].strip("<>")
    if not target or target.startswith((
        "https://", "http://", "mailto:", "tel:", "#", "data:", "javascript:", "//"
    )):
        return
    # srcset can contain multiple comma-separated candidates.
    for candidate in target.split(","):
        raw_path = candidate.strip().split()[0].split("#", 1)[0].split("?", 1)[0]
        if not raw_path:
            continue
        path = unquote(raw_path)
        checked += 1
        resolved = (ROOT / path.lstrip("/")) if path.startswith("/") else (source.parent / path)
        if not resolved.exists():
            errors.append(f"{source.relative_to(ROOT)}: missing local target {candidate.strip()}")

for name in FILES:
    source = ROOT / name
    if not source.is_file():
        errors.append(f"{name}: file missing")
        continue
    text = source.read_text(encoding="utf-8", errors="replace")
    text = CODE_FENCE.sub("", text)
    for target in MD_LINK.findall(text):
        check_target(source, target)
    for target in HTML_ATTR.findall(text):
        check_target(source, target)

if errors:
    print("\n".join(errors))
    sys.exit(1)
print(f"Checked {len(FILES)} tracked Markdown/HTML/XML documents and {checked} local targets: all resolve.")
