#!/usr/bin/env python3
"""Fail CI when repository documentation drifts from its declared sources of truth."""
from __future__ import annotations

import json
import os
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
errors: list[str] = []
warnings: list[str] = []

def read(path: str) -> str:
    file = ROOT / path
    if not file.is_file():
        errors.append(f"required file missing: {path}")
        return ""
    return file.read_text(encoding="utf-8")

readme = read("README.md")
readme_fa = read("README.fa.md")
status = read("docs/STATUS.md")
version = read("VERSION").strip()
app_gradle = read("app/build.gradle")
changelog = read("CHANGELOG.md")

# Bilingual READMEs must retain the same heading-level structure.
heading_levels = lambda text: [len(m.group(1)) for line in text.splitlines()
                               if (m := re.match(r"^(#{1,6})\s+", line))]
if heading_levels(readme) != heading_levels(readme_fa):
    errors.append("README.md and README.fa.md heading structures differ")

for name, document in (("README.md", readme), ("README.fa.md", readme_fa)):
    if "[docs/STATUS.md](docs/STATUS.md)" not in document:
        errors.append(f"{name} must link mutable project status to docs/STATUS.md")
if re.search(r"Project state\s*[—-]\s*\d|وضعیت پروژه\s*[—-]\s*[۰-۹0-9]", readme + "\n" + readme_fa):
    errors.append("README files must not contain a hardcoded mutable project-state date")

# Milestone identifiers in the two README tables must agree and exist in STATUS.
def milestone_ids(text: str) -> set[str]:
    found: set[str] = set()
    for line in text.splitlines():
        if not line.startswith("|"):
            continue
        cells = [cell.strip() for cell in line.strip().strip("|").split("|")]
        if len(cells) < 3:
            continue
        first = cells[0]
        for match in re.finditer(r"UX-(\d{2})\s*[.…]{1,3}\s*UX-(\d{2})", first):
            start, end = int(match.group(1)), int(match.group(2))
            found.update(f"UX-{n:02d}" for n in range(start, end + 1))
        found.update(re.findall(r"NATIVE-\d+(?:\.\d+)?", first))
        found.update(re.findall(r"UX-\d{2}", first))
    return found

def all_milestone_ids(text: str) -> set[str]:
    found = set(re.findall(r"\b(?:NATIVE-\d+(?:\.\d+)?|UX-\d{2})\b", text))
    for match in re.finditer(r"UX-(\d{2})\s*[.…]{1,3}\s*UX-(\d{2})", text):
        start, end = int(match.group(1)), int(match.group(2))
        found.update(f"UX-{n:02d}" for n in range(start, end + 1))
    return found

en_ids, fa_ids, status_ids = milestone_ids(readme), milestone_ids(readme_fa), all_milestone_ids(status)
if en_ids != fa_ids:
    errors.append(f"README milestone tables differ: en-only={sorted(en_ids-fa_ids)}, fa-only={sorted(fa_ids-en_ids)}")
missing = (en_ids | fa_ids) - status_ids
if missing:
    errors.append(f"README milestone IDs missing from docs/STATUS.md: {sorted(missing)}")

def classify_milestone_state(value: str) -> str:
    text = value.casefold()
    if any(word in text for word in ("blocked", "مسدود")):
        return "blocked"
    if any(word in text for word in ("implemented", "integrated", "merged", "done", "پیاده‌سازی شده", "ادغام شد", "انجام شده")):
        return "implemented"
    if any(word in text for word in ("partial", "in progress", "incomplete", "remain", "open", "removed", "verified", "ناقص", "باز", "در حال")):
        return "partial"
    return "unknown"

def table_milestone_states(document: str, state_column: int = 2) -> dict[str, str]:
    states: dict[str, str] = {}
    for line in document.splitlines():
        if not line.startswith("|"):
            continue
        cells = [cell.strip() for cell in line.strip().strip("|").split("|")]
        if len(cells) < 3:
            continue
        first, state = cells[0], cells[state_column]
        ids = set(re.findall(r"NATIVE-\d+(?:\.\d+)?|UX-\d{2}", first))
        for match in re.finditer(r"UX-(\d{2})\s*[.…]{1,3}\s*UX-(\d{2})", first):
            start, end = int(match.group(1)), int(match.group(2))
            ids.update(f"UX-{n:02d}" for n in range(start, end + 1))
        for milestone in ids:
            states[milestone] = classify_milestone_state(state)
    return states

en_states = table_milestone_states(readme)
fa_states = table_milestone_states(readme_fa)
status_states = table_milestone_states(status, state_column=1)
# STATUS records the UX range in its narrative summary rather than individual table rows.
if re.search(r"UX-00.{0,12}UX-07.{0,100}(?:Partial|ناقص)", status, re.IGNORECASE):
    status_states.update({f"UX-{n:02d}": "partial" for n in range(8)})
for milestone in sorted(en_ids):
    expected = status_states.get(milestone, "unknown")
    if en_states.get(milestone, "unknown") != fa_states.get(milestone, "unknown"):
        errors.append(f"README milestone state differs between languages for {milestone}")
    if expected == "unknown":
        errors.append(f"docs/STATUS.md has no normalized state for {milestone}")
    elif en_states.get(milestone, "unknown") != expected:
        errors.append(f"README milestone state for {milestone} differs from STATUS: README={en_states.get(milestone)}, STATUS={expected}")

# VERSION is the canonical default version; build.gradle may override it only via APP_VERSION_NAME.
version_match = re.search(r"versionName\(System\.getenv\('APP_VERSION_NAME'\)\s*\?:\s*'([^']+)'", app_gradle)
if not version_match:
    errors.append("could not locate the default app versionName in app/build.gradle")
elif version_match.group(1) != version:
    errors.append(f"VERSION ({version}) differs from app/build.gradle default versionName ({version_match.group(1)})")
if not re.search(r"^##\s+Unreleased\b", changelog, re.MULTILINE):
    errors.append("CHANGELOG.md must start its change history with an Unreleased section")

# Donation address is a protected value: all public copies must match exactly.
CODE_FENCE = re.compile(r"(?ms)^\s*\x60{3}.*?^\s*\x60{3}")
wallet_pattern = re.compile(r"\bT[A-Za-z0-9]{33}\b")
wallet_files = ["README.md", "README.fa.md", "docs/community/DONATE.md"]
wallets = {}
for path in wallet_files:
    wallets[path] = sorted(set(wallet_pattern.findall(read(path))))
if not wallets[wallet_files[0]] or any(wallets[p] != wallets[wallet_files[0]] for p in wallet_files[1:]):
    errors.append("donation wallet address mismatch or missing address across README.md, README.fa.md and docs/community/DONATE.md")

# Reuse the canonical relative-link checker so this gate fails on broken local links.
if not os.environ.get("DOCS_SYNC_LOCAL_ONLY") and not os.environ.get("DOCS_SYNC_SKIP_LINKS"):
    link_check = subprocess.run(
        [sys.executable, str(ROOT / "scripts/check-repo-links.py")],
        cwd=ROOT, text=True, capture_output=True,
    )
    if link_check.returncode:
        errors.append("relative link validation failed: " + (link_check.stdout + link_check.stderr).strip())

# In CI, verify every explicit PR reference and full commit SHA in current governance docs.
# Batch lookups through GitHub GraphQL instead of issuing one REST request per reference.
# The old per-reference REST loop exhausted the GitHub App installation rate limit on
# the repository's historical-but-valid PR/SHA corpus and falsely reported references missing.
repo = os.environ.get("GITHUB_REPOSITORY", "kian-irani/trader-apk-project")
token = os.environ.get("GH_TOKEN") or os.environ.get("GITHUB_TOKEN")
gh_env = os.environ.copy()
if token:
    gh_env["GH_TOKEN"] = token
if not os.environ.get("DOCS_SYNC_LOCAL_ONLY") and token and subprocess.run(["gh", "--version"], capture_output=True).returncode == 0:
    tracked_docs = subprocess.check_output(
        ["git", "ls-files", "*.md"], cwd=ROOT, text=True
    ).splitlines()
    docs = [
        path for path in tracked_docs
        if not path.startswith("docs/archive/")
        and path not in {"docs/SYNC_REPORT.md", "docs/REPO_MAP.md"}
    ]
    corpus = "\n".join(CODE_FENCE.sub("", read(path)) for path in docs)
    pr_numbers = sorted(set(re.findall(r"\bPR\s*#(\d+)\b", corpus)), key=int)
    shas = sorted(set(re.findall(r"\b[0-9a-f]{40}\b", corpus, re.IGNORECASE)))

    owner, repository_name = repo.split("/", 1)
    fields: list[tuple[str, str, str]] = []
    for number in pr_numbers:
        alias = f"pr_{number}"
        fields.append((alias, f"{alias}: pullRequest(number: {int(number)}) {{ number }}", f"PR #{number}"))
    for index, sha in enumerate(shas):
        alias = f"commit_{index}"
        fields.append((alias, f"{alias}: object(expression: {json.dumps(sha)}) {{ oid }}", f"commit SHA {sha}"))

    batch_size = 40
    for offset in range(0, len(fields), batch_size):
        batch = fields[offset:offset + batch_size]
        selections = " ".join(field[1] for field in batch)
        query = (
            "query { repository("
            f"owner: {json.dumps(owner)}, name: {json.dumps(repository_name)}"
            f") {{ {selections} }} }}"
        )
        result = subprocess.run(
            ["gh", "api", "graphql", "-f", f"query={query}"],
            cwd=ROOT, env=gh_env, capture_output=True, text=True,
        )
        if result.returncode:
            detail = (result.stderr or result.stdout).strip().splitlines()
            errors.append(
                "GitHub GraphQL reference validation failed for batch "
                f"{offset // batch_size + 1}: " + (detail[-1] if detail else "unknown API error")
            )
            continue
        try:
            payload = json.loads(result.stdout)
        except json.JSONDecodeError as exc:
            errors.append(f"GitHub GraphQL reference validation returned invalid JSON: {exc}")
            continue
        if payload.get("errors"):
            messages = "; ".join(
                str(item.get("message", "unknown GraphQL error"))
                for item in payload["errors"]
            )
            errors.append(f"GitHub GraphQL reference validation failed: {messages}")
            continue
        repository = (payload.get("data") or {}).get("repository")
        if repository is None:
            errors.append("GitHub GraphQL reference validation returned no repository object")
            continue
        for alias, _, label in batch:
            if repository.get(alias) is None:
                errors.append(f"referenced {label} does not exist or is inaccessible")
elif not os.environ.get("DOCS_SYNC_LOCAL_ONLY"):
    warnings.append("GitHub PR/SHA existence checks skipped outside authenticated Heavy validation")


if warnings:
    print("\n".join(f"WARNING: {item}" for item in warnings))
if errors:
    print("\n".join(f"ERROR: {item}" for item in errors))
    sys.exit(1)
print("Documentation sync passed: bilingual structure, milestone IDs, version, changelog, wallet integrity and local links are consistent.")
