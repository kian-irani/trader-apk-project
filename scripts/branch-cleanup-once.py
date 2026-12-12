#!/usr/bin/env python3
"""One-time, fail-closed branch cleanup. Dry-run by default; requires gh + git."""
from __future__ import annotations
import argparse, json, subprocess, sys, time
from urllib.parse import quote

REPO = "kian-irani/trader-apk-project"
MANIFEST = "docs/archive/branch-cleanup-candidates.txt"

NETWORK_GIT_COMMANDS = {"fetch", "ls-remote", "push"}
TRANSIENT_GIT_NETWORK_ERRORS = (
    "http2 framing layer",
    "http/2 stream",
    "curl 56",
    "curl 92",
    "connection reset",
    "connection timed out",
    "operation timed out",
    "remote end hung up unexpectedly",
    "could not resolve host",
    "temporary failure in name resolution",
    "502 bad gateway",
    "503 service unavailable",
    "504 gateway timeout",
)


def is_transient_git_network_error(stderr: str) -> bool:
    message = stderr.lower()
    return any(marker in message for marker in TRANSIENT_GIT_NETWORK_ERRORS)


def run(args, *, check=True, capture=True):
    command = list(args)
    is_network_git = (
        len(command) > 1 and command[0] == "git" and command[1] in NETWORK_GIT_COMMANDS
    )
    # Avoid the intermittent GitHub HTTP/2 framing failure observed on ls-remote.
    # Retry only network operations and only for known transient transport failures.
    if is_network_git:
        command = [command[0], "-c", "http.version=HTTP/1.1", *command[1:]]
    max_attempts = 3 if is_network_git else 1

    for attempt in range(1, max_attempts + 1):
        p = subprocess.run(
            command,
            text=True,
            stdout=subprocess.PIPE if capture else None,
            stderr=subprocess.PIPE if capture else None,
        )
        if not check or p.returncode == 0:
            return p
        error_text = p.stderr or ""
        if (
            attempt == max_attempts
            or not is_network_git
            or not is_transient_git_network_error(error_text)
        ):
            raise RuntimeError(
                f"command failed ({p.returncode}): {' '.join(args)}\\n{error_text}"
            )
        print(
            f"Transient Git transport failure on attempt {attempt}/{max_attempts}; retrying.",
            file=sys.stderr,
        )
        time.sleep(0.75 * attempt)

    raise RuntimeError(f"command failed: {' '.join(args)}")
def gh_json(endpoint):
    return json.loads(run(["gh", "api", endpoint]).stdout)

def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--apply", action="store_true", help="write archive tags and, in normal mode, delete approved refs")
    ap.add_argument("--archive-only", action="store_true", help="archive every eligible candidate tip and retain all branches")
    args = ap.parse_args()
    run(["gh", "auth", "status"])
    run(["git", "remote", "get-url", "origin"])
    with open(MANIFEST, encoding="utf-8") as f:
        candidates = [line.strip() for line in f if line.strip() and not line.lstrip().startswith("#")]
    if len(candidates) != len(set(candidates)):
        raise SystemExit("duplicate branch names in manifest; aborting")
    main_sha = gh_json(f"repos/{REPO}/git/ref/heads/main")["object"]["sha"]
    branches = {}
    # GitHub CLI handles pagination; each line is one JSON object.
    raw = run(["gh", "api", "--paginate", f"repos/{REPO}/branches?per_page=100",
               "--jq", '.[] | {name, sha: .commit.sha, protected} | @json']).stdout
    for line in raw.splitlines():
        item = json.loads(line)
        branches[item["name"]] = item
    open_raw = run(["gh", "api", "--paginate", f"repos/{REPO}/pulls?state=open&per_page=100",
                    "--jq", f'.[] | select(.head.repo.full_name == "{REPO}") | .head.ref']).stdout
    open_heads = set(open_raw.splitlines())
    mode = ("ARCHIVE-ONLY " if args.archive_only else "") + ("APPLY" if args.apply else "DRY-RUN")
    print(f"main={main_sha}; candidates={len(candidates)}; open_pr_heads={len(open_heads)}; mode={mode}")
    for name in candidates:
        if name == "main" or name in open_heads:
            print(f"KEEP protected/open-PR: {name}"); continue
        item = branches.get(name)
        if not item:
            print(f"SKIP already absent: {name}"); continue
        if item.get("protected"):
            print(f"KEEP protected: {name}"); continue
        sha = item["sha"]
        refspec = f"+refs/heads/{name}:refs/remotes/origin/{name}"
        run(["git", "fetch", "--no-tags", "origin", refspec, "+refs/heads/main:refs/remotes/origin/main"])
        fetched_main = run(["git", "rev-parse", "refs/remotes/origin/main"]).stdout.strip()
        if fetched_main != main_sha:
            raise RuntimeError("main moved during cleanup; abort and regenerate the candidate snapshot")
        fetched_tip = run(["git", "rev-parse", f"refs/remotes/origin/{name}"]).stdout.strip()
        if fetched_tip != sha:
            print(f"KEEP changed-tip race: {name}; rerun with a fresh snapshot"); continue
        if args.archive_only:
            tag = f"archive/{name}"
            remote = run(["git", "ls-remote", "origin", f"refs/tags/{tag}", f"refs/tags/{tag}^{{}}"]).stdout
            remote_lines = [line.split()[0] for line in remote.splitlines() if line.strip()]
            if remote_lines and (len(remote_lines) != 2 or remote_lines[-1] != sha or remote_lines[0] == remote_lines[-1]):
                print(f"KEEP tag collision/non-annotated archive tag: {name}"); continue
            if remote_lines:
                print(f"ALREADY ARCHIVED: {name} -> {tag} ({sha})")
            else:
                print(f"{'ARCHIVE' if args.apply else 'WOULD ARCHIVE'} and KEEP branch: {name} -> {tag} ({sha})")
            if args.apply and not remote_lines:
                local_tag = run(["git", "rev-parse", "--verify", f"refs/tags/{tag}^{{}}"], check=False)
                if local_tag.returncode == 0:
                    if local_tag.stdout.strip() != sha:
                        print(f"KEEP local tag collision: {name}"); continue
                    tag_object = run(["git", "cat-file", "-t", f"refs/tags/{tag}"]).stdout.strip()
                    if tag_object != "tag":
                        print(f"KEEP local tag is not annotated: {name}"); continue
                else:
                    run(["git", "-c", "user.name=GitHub Actions", "-c", "user.email=github-actions[bot]@users.noreply.github.com", "tag", "-a", tag, sha, "-m", f"Archived branch {name} before project-end cleanup"])
                run(["git", "push", "origin", f"refs/tags/{tag}"])
                verify = run(["git", "ls-remote", "origin", f"refs/tags/{tag}", f"refs/tags/{tag}^{{}}"]).stdout
                verified_lines = [line.split()[0] for line in verify.splitlines() if line.strip()]
                if len(verified_lines) != 2 or verified_lines[-1] != sha or verified_lines[0] == verified_lines[-1]:
                    raise RuntimeError(f"annotated archive tag verification failed; branch retained: {name}")
            continue
        if run(["git", "merge-base", "--is-ancestor", f"refs/remotes/origin/{name}",
                "refs/remotes/origin/main"], check=False).returncode == 0:
            tag = f"archive/{name}"
            remote = run(["git", "ls-remote", "origin", f"refs/tags/{tag}", f"refs/tags/{tag}^{{}}"]).stdout
            remote_lines = [line.split()[0] for line in remote.splitlines() if line.strip()]
            if len(remote_lines) != 2 or remote_lines[-1] != sha or remote_lines[0] == remote_lines[-1]:
                print(f"KEEP merged legacy branch; archive tag missing or tip mismatch: {name}"); continue
            print(f"{'DELETE' if args.apply else 'WOULD DELETE'} merged and archived: {name} ({sha})")
            if args.apply:
                run(["gh", "api", "--method", "DELETE",
                     f"repos/{REPO}/git/refs/heads/{quote(name, safe='')}"])
            continue
        tag = f"archive/{name}"
        remote = run(["git", "ls-remote", "origin", f"refs/tags/{tag}", f"refs/tags/{tag}^{{}}"]).stdout
        remote_lines = [line.split()[0] for line in remote.splitlines() if line.strip()]
        if remote_lines:
            # Annotated tags have both a tag-object ref and a peeled commit ref.
            if len(remote_lines) != 2 or remote_lines[-1] != sha or remote_lines[0] == remote_lines[-1]:
                print(f"KEEP tag collision/non-annotated archive tag: {name}"); continue
        print(f"{'ARCHIVE+DELETE' if args.apply else 'WOULD ARCHIVE+DELETE'} diverged: {name} -> {tag} ({sha})")
        if args.apply:
            if not remote_lines:
                local_tag = run(["git", "rev-parse", "--verify", f"refs/tags/{tag}^{{}}"], check=False)
                if local_tag.returncode == 0:
                    if local_tag.stdout.strip() != sha:
                        print(f"KEEP local tag collision: {name}"); continue
                    tag_object = run(["git", "cat-file", "-t", f"refs/tags/{tag}"]).stdout.strip()
                    if tag_object != "tag":
                        print(f"KEEP local tag is not annotated: {name}"); continue
                else:
                    run(["git", "-c", "user.name=GitHub Actions", "-c", "user.email=github-actions[bot]@users.noreply.github.com", "tag", "-a", tag, sha, "-m", f"Archived branch {name} before one-time cleanup"])
                run(["git", "push", "origin", f"refs/tags/{tag}"])
                verify = run(["git", "ls-remote", "origin", f"refs/tags/{tag}", f"refs/tags/{tag}^{{}}"]).stdout
                verified_lines = [line.split()[0] for line in verify.splitlines() if line.strip()]
                if len(verified_lines) != 2 or verified_lines[-1] != sha or verified_lines[0] == verified_lines[-1]:
                    raise RuntimeError(f"annotated archive tag verification failed; branch retained: {name}")
            run(["gh", "api", "--method", "DELETE",
                 f"repos/{REPO}/git/refs/heads/{quote(name, safe='')}"])
    print("Finished. Refs not in the checked-in manifest were not touched.")

if __name__ == "__main__":
    try: main()
    except Exception as exc:
        print(f"ABORTED: {exc}", file=sys.stderr); sys.exit(1)
