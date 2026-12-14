#!/usr/bin/env python3
"""Disabled legacy archive/cleanup command; bounded Git retry helper remains for regression tests."""
from __future__ import annotations

import subprocess
import sys
import time

NETWORK_GIT_COMMANDS = {"fetch", "ls-remote"}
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
    # Retry only read-only network operations and only known transient transport failures.
    if is_network_git:
        command = [command[0], "-c", "http.version=HTTP/1.1", *command[1:]]
    max_attempts = 3 if is_network_git else 1

    for attempt in range(1, max_attempts + 1):
        process = subprocess.run(
            command,
            text=True,
            stdout=subprocess.PIPE if capture else None,
            stderr=subprocess.PIPE if capture else None,
        )
        if not check or process.returncode == 0:
            return process
        error_text = process.stderr or ""
        if (
            attempt == max_attempts
            or not is_network_git
            or not is_transient_git_network_error(error_text)
        ):
            raise RuntimeError(
                f"command failed ({process.returncode}): {' '.join(args)}\n{error_text}"
            )
        print(
            f"Transient Git transport failure on attempt {attempt}/{max_attempts}; retrying.",
            file=sys.stderr,
        )
        time.sleep(0.75 * attempt)

    raise RuntimeError(f"command failed: {' '.join(args)}")


def main() -> int:
    print(
        "Disabled: legacy branch archive/cleanup is retired. "
        "No tags or refs are created or deleted. "
        "Use only the guarded Safe topic branch cleanup workflow for eligible refs.",
        file=sys.stderr,
    )
    return 2


if __name__ == "__main__":
    raise SystemExit(main())
