#!/usr/bin/env python3
"""Check repository-local Markdown and HTML asset links in canonical launch docs."""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
FILES = [
    "README.md", "README.fa.md", "CONTRIBUTING.md", "PRIVACY.md",
    "docs/README.md", "docs/BRAND.md", "docs/PLAN.md", "docs/MASTER_ROADMAP.md", "docs/STRUCTURE.md", "docs/DECISIONS.md", "docs/GETTING_STARTED.md",
    "docs/STATUS.md", "docs/SYNC_REPORT.md", "docs/REPO_MAP.md", "docs/PROJECT_STATUS.md", "docs/FEATURES.md",
    "docs/ARCHITECTURE.md", "docs/BUILD_AND_TEST.md", "docs/PRODUCT_SCOPE.md",
    "docs/INSTALL.md", "docs/USER-GUIDE.md", "docs/ROUTINE-PLANNER.md", "docs/METATRADER-LOGGING.md",
    "docs/FAQ.md", "docs/TROUBLESHOOTING.md", "docs/BUILDING.md",
    "docs/TRANSLATIONS.md", "docs/SCREENSHOTS.md", "docs/REPO-SETTINGS.md",
    "docs/REPOSITORY_PROFILE.md", "docs/PROFILE-README-SNIPPET.md", "docs/governance/MASTER_PROJECT_INSTRUCTIONS.md", "docs/community/DONATE.md", "docs/releases/LEGACY_APK.md",
    "docs/issues-drafts.md", "docs/DISCUSSIONS.md", "docs/STORE-LISTING.md",
]
MD_LINK = re.compile(r"!?(?:\[[^\]]*\])\(([^)]+)\)")
HTML_ATTR = re.compile(r'(?:src|href|srcset)="([^"]+)"')
errors = []
checked = 0

def check_target(source: Path, target: str) -> None:
    global checked
    target = target.strip().split()[0].strip("<>")
    if not target or target.startswith(("https://", "http://", "mailto:", "tel:", "#", "data:")):
        return
    # srcset can contain multiple comma-separated candidates.
    for candidate in target.split(","):
        path = candidate.strip().split()[0].split("#", 1)[0].split("?", 1)[0]
        if not path:
            continue
        checked += 1
        resolved = (source.parent / path).resolve()
        if not resolved.exists():
            errors.append(f"{source.relative_to(ROOT)}: missing local target {candidate.strip()}")

for name in FILES:
    source = ROOT / name
    if not source.is_file():
        errors.append(f"{name}: file missing")
        continue
    text = source.read_text(encoding="utf-8")
    for target in MD_LINK.findall(text):
        check_target(source, target)
    for target in HTML_ATTR.findall(text):
        check_target(source, target)

if errors:
    print("\n".join(errors))
    sys.exit(1)
print(f"Checked {len(FILES)} canonical Markdown files and {checked} local targets: all resolve.")
