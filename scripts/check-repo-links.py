#!/usr/bin/env python3
"""Check repository-local links in canonical launch documentation."""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
FILES = [
    "README.md", "README.fa.md", "CONTRIBUTING.md", "PRIVACY.md",
    "ROADMAP.md", "docs/README.md", "docs/BRAND.md", "docs/INSTALL.md",
    "docs/USER-GUIDE.md", "docs/METATRADER-LOGGING.md", "docs/FAQ.md",
    "docs/TROUBLESHOOTING.md", "docs/BUILDING.md", "docs/TRANSLATIONS.md",
    "docs/SCREENSHOTS.md", "docs/REPO-SETTINGS.md",
    "docs/PROFILE-README-SNIPPET.md", "docs/issues-drafts.md",
    "docs/DISCUSSIONS.md", "docs/STORE-LISTING.md",
]
PATTERN = re.compile(r"!?(?:\[[^\]]*\])\(([^)]+)\)")
errors = []
for name in FILES:
    source = ROOT / name
    if not source.is_file():
        errors.append(f"{name}: file missing")
        continue
    for target in PATTERN.findall(source.read_text(encoding="utf-8")):
        target = target.strip().split()[0].strip("<>")
        if not target or target.startswith(("https://", "http://", "mailto:", "tel:", "#")):
            continue
        path = target.split("#", 1)[0].split("?", 1)[0]
        if not path:
            continue
        resolved = (source.parent / path).resolve()
        if not resolved.exists():
            errors.append(f"{name}: missing local target {target}")
if errors:
    print("\n".join(errors))
    sys.exit(1)
print(f"Checked {len(FILES)} canonical Markdown files: all local links resolve.")
