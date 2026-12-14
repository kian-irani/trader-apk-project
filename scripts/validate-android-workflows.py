#!/usr/bin/env python3
"""Enforce the repository's main-push / heavy-release Android CI policy."""
from __future__ import annotations
import re
import sys
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
VERIFY_FLAG = "-Proborazzi.test.verify=true"

def fail(message: str) -> None:
    print(f"ERROR: {message}", file=sys.stderr)
    raise SystemExit(1)

def read(relative: str) -> str:
    path = ROOT / relative
    if not path.is_file():
        fail(f"required workflow or script is missing: {relative}")
    return path.read_text(encoding="utf-8")

def require(text: str, values: tuple[str, ...], label: str) -> None:
    for value in values:
        if value not in text:
            fail(f"{label} is missing required policy: {value}")

def main() -> None:
    wrapper = ROOT / "gradle/wrapper/gradle-wrapper.properties"
    if not wrapper.is_file() or "gradle-8.14.8-" not in wrapper.read_text(encoding="utf-8"):
        fail("committed Gradle Wrapper must remain pinned to 8.14.8")
    settings = read("settings.gradle")
    mirror = "https://maven-central.storage-download.googleapis.com/maven2"
    if mirror not in settings or settings.index(mirror) > settings.index("mavenCentral()"):
        fail("Gradle dependency resolution must prefer the resilient Maven Central mirror")
    app = read("app/build.gradle")
    require(app, ('providers.gradleProperty("fastCi")', ".getOrElse(true)",
                  "NotificationListenerAccessTest.kt", "excludeTestsMatching"),
            "Gradle fast-test split")
    fast = read(".github/workflows/ci.yml")
    require(fast, ("pull_request:", "cancel-in-progress: ${{ github.event_name == 'pull_request' }}",
        "name: Android Debug + Room schema", "python3 scripts/validate-room-schemas.py",
        "python3 scripts/validate-native-safety.py", "python3 scripts/validate-native-runtime.py",
        "python3 scripts/validate-native-quality.py", "python3 scripts/test-docs-sync-policy.py",
        'DOCS_SYNC_LOCAL_ONLY: "1"', "python3 scripts/check-docs-sync.py", "-PfastCi=true testDebugUnitTest assembleDebug"),
        "Fast Gate")
    if "lintDebug" in fast or VERIFY_FLAG in fast:
        fail("Fast Gate must not run lintDebug or Roborazzi verification")
    if any(item in fast for item in ("test-legacy-js.sh", "actionlint", "dependency-review-action")):
        fail("Fast Gate must not run legacy, workflow-lint or dependency-review suites")
    if "permissions:\n  contents: read" not in fast:
        fail("Fast Gate must use minimal contents:read permissions")
    heavy = read(".github/workflows/release.yml")
    require(heavy, ("v*-preview.*", "schedule:", "workflow_dispatch:",
        "-PfastCi=false", VERIFY_FLAG, "testDebugUnitTest lintDebug assembleDebug",
        "docs/archive/legacy-web/scripts/check-legacy-js-syntax.sh", "docs/archive/legacy-web/scripts/test-legacy-js.sh",
        "actionlint -color .github/workflows/*.yml", "python3 scripts/check-docs-sync.py",
        "python3 scripts/check-repo-links.py", "python -m pip install --disable-pip-version-check cairosvg pillow", "scripts/render-artwork.py --out artwork-export",
        "actions/dependency-review-action@v5", "github/codeql-action/init@v4",
        "name: Heavy gate", "needs: heavy-gate", "github.ref_type == 'tag'",
        "Android Debug + Room schema", "git rev-parse FETCH_HEAD", "gh release create"),
        "Heavy suite and exact-SHA release")
    if re.search(r"(?m)^\s+pull_request:", heavy):
        fail("Heavy suite must never trigger directly on ordinary pull requests")
    signed = read(".github/workflows/build.yml")
    if "Verify Heavy gate on the exact source SHA" not in signed:
        fail("signed manual release must verify Heavy gate before reading signing secrets")
    if signed.index("Verify Heavy gate on the exact source SHA") > signed.index("KEYSTORE_B64"):
        fail("signed manual release must verify Heavy gate before accessing signing secrets")
    phase = read(".github/workflows/phase-preview-release.yml")
    require(phase, ("workflow_dispatch:", "Verify Heavy gate on this exact source SHA"), "Phase preview")
    if re.search(r"(?m)^\s+push:", phase):
        fail("phase preview must not publish from arbitrary release/phase-* branch pushes")
    for path in (".github/workflows/room-schema-record.yml",
                 ".github/workflows/screenshot-record.yml",
                 ".github/workflows/screenshot-baseline-commit.yml"):
        content = read(path)
        require(content, ("workflow_dispatch:",), f"manual-only workflow {path}")
        if re.search(r"(?m)^\s+(push|pull_request):", content):
            fail(f"{path} must be manual-only")
    for path in (".github/workflows/codeql.yml",
                 ".github/workflows/dependency-review.yml",
                 ".github/workflows/link-check.yml"):
        if re.search(r"(?m)^\s+pull_request:", read(path)):
            fail(f"{path} must not add a heavy check to ordinary PRs")
    require(read(".github/workflows/artwork-export.yml"),
            ("pull_request:", "paths:", "'assets/**'", "scripts/render-artwork.py"),
            "Artwork path filter")
    if (ROOT / ".github/workflows/web-validation.yml").exists():
        fail("the retired Web/PWA sync workflow must not remain active")
    legacy = read(".github/workflows/legacy-archive-validation.yml")
    require(legacy, ("pull_request:", "cancel-in-progress: ${{ github.event_name == 'pull_request' }}", "paths:", "'docs/archive/legacy-web/**'",
        "bash docs/archive/legacy-web/scripts/check-legacy-js-syntax.sh",
        "bash docs/archive/legacy-web/scripts/test-legacy-js.sh"),
        "Legacy archive regression path filter")
    for path in (
        "docs/archive/legacy-web/scripts/check-legacy-js-syntax.sh",
        "docs/archive/legacy-web/scripts/test-legacy-js.sh",
        "docs/archive/legacy-web/tests/mt.js",
        "docs/archive/legacy-web/tests/static-assets.js",
        "docs/archive/legacy-web/web/index.html",
        "docs/archive/legacy-web/android-assets/index.html",
    ):
        read(path)
    workflow_lint = read(".github/workflows/workflow-lint.yml")
    require(workflow_lint,
            ("pull_request:", "paths:", "'.github/workflows/**'",
             "'scripts/branch-cleanup-policy.cjs'", "'scripts/branch-cleanup-policy.test.cjs'",
             "'scripts/branch-cleanup-once.py'", "'scripts/test-branch-cleanup-once.py'",
             "actions/setup-node@v7", "python3 scripts/test-branch-cleanup-once.py",
             "node --test scripts/branch-cleanup-policy.test.cjs", "actionlint"),
            "Workflow lint path filter and branch cleanup tests")
    cleanup = read(".github/workflows/delete-merged-topic-branch.yml")
    guards = ("push:\n    branches: [main]",
        "github.event_name == 'push' || github.event_name == 'workflow_dispatch'",
        "uses: actions/checkout@v5",
        "if (branchName === 'main' || branch.protected || openHeads.has(branchName)",
        "legacyCandidates.has(branchName)",
        "docs/archive/branch-cleanup-candidates.txt",
        "findSafeSquashMergePr", "isMergeCommitReachableFromMain",
        "compareCommitsWithBasehead", "isFullyContainedInMain(comparison.data)",
        "latestBranch.data.commit.sha !== branchSha", "await branchHasOpenPullRequest(branchName)",
        "isMissingGitHubRef(error)", "shouldRetryGitHubRequest(error, attempt, 3)")
    for guard in guards:
        if guard not in cleanup:
            fail(f"safe topic branch cleanup is missing required guard: {guard}")
    if any(item in cleanup for item in ("docs/SYNC_REPORT.md", "hasRecordedExactSha", "inventoryText")):
        fail("safe topic branch cleanup must not depend on a committed branch/SHA inventory")
    archive_workflow = read(".github/workflows/archive-legacy-branches.yml")
    require(archive_workflow, ("push:\n    branches: [main]",
        "workflow_dispatch", "contents: write", "pull-requests: read",
        "uses: actions/checkout@v5",
        "python3 scripts/test-branch-cleanup-once.py",
        "python3 scripts/branch-cleanup-once.py --archive-only --apply"),
        "Non-destructive legacy branch archive workflow")
    if any(item in archive_workflow for item in ("deleteRef", "--method DELETE", "gh api --method DELETE")):
        fail("legacy archive workflow must not delete branch refs")
    archive_script = read("scripts/branch-cleanup-once.py")
    require(archive_script, ("--archive-only", "archive/{name}", "git", "ls-remote",
        "user.name=GitHub Actions", "user.email=github-actions[bot]",
        "KEEP merged legacy branch; archive tag missing or tip mismatch",
        "remote_lines[-1] != sha", "TRANSIENT_GIT_NETWORK_ERRORS",
        "http.version=HTTP/1.1", "is_transient_git_network_error"),
        "Annotated archive-only and verified final cleanup script")
    archive_block = archive_script.split("if args.archive_only:", 1)[1].split(
        'if run(["git", "merge-base",', 1
    )[0]
    if "DELETE" in archive_block or "gh api" in archive_block or "continue" not in archive_block:
        fail("archive-only mode must retain legacy refs and continue before final deletion")
    print("OK: Fast Gate is lean; Heavy validation covers release/schedule/manual; exact-SHA gates and path-filtered checks are enforced.")

if __name__ == "__main__":
    main()
