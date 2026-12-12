#!/usr/bin/env python3
"""Unit tests for fail-closed retries in the legacy branch archive script."""
from __future__ import annotations

import importlib.util
import subprocess
import unittest
from pathlib import Path
from unittest.mock import patch

SCRIPT = Path(__file__).with_name("branch-cleanup-once.py")
SPEC = importlib.util.spec_from_file_location("branch_cleanup_once", SCRIPT)
assert SPEC is not None and SPEC.loader is not None
MODULE = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(MODULE)


class GitNetworkRetryTests(unittest.TestCase):
    def test_transient_http2_failure_retries_with_http11_and_succeeds(self) -> None:
        failed = subprocess.CompletedProcess(
            args=[], returncode=128, stdout="", stderr="fatal: Error in the HTTP2 framing layer"
        )
        succeeded = subprocess.CompletedProcess(
            args=[], returncode=0, stdout="abc refs/tags/archive/example\n", stderr=""
        )
        with patch.object(MODULE.subprocess, "run", side_effect=[failed, succeeded]) as invoke, patch.object(
            MODULE.time, "sleep"
        ) as sleep:
            result = MODULE.run(["git", "ls-remote", "origin", "refs/tags/archive/example"])

        self.assertIn("refs/tags/archive/example", result.stdout)
        self.assertEqual(invoke.call_count, 2)
        self.assertEqual(
            invoke.call_args_list[0].args[0][1:4],
            ["-c", "http.version=HTTP/1.1", "ls-remote"],
        )
        sleep.assert_called_once_with(0.75)

    def test_non_transient_git_failure_is_not_retried(self) -> None:
        failed = subprocess.CompletedProcess(
            args=[], returncode=128, stdout="", stderr="fatal: repository not found"
        )
        with patch.object(MODULE.subprocess, "run", return_value=failed) as invoke, patch.object(
            MODULE.time, "sleep"
        ) as sleep:
            with self.assertRaisesRegex(RuntimeError, "repository not found"):
                MODULE.run(["git", "ls-remote", "origin", "refs/tags/archive/example"])

        invoke.assert_called_once()
        sleep.assert_not_called()

    def test_local_git_commands_are_not_retried(self) -> None:
        failed = subprocess.CompletedProcess(
            args=[], returncode=128, stdout="", stderr="Error in the HTTP2 framing layer"
        )
        with patch.object(MODULE.subprocess, "run", return_value=failed) as invoke, patch.object(
            MODULE.time, "sleep"
        ) as sleep:
            with self.assertRaises(RuntimeError):
                MODULE.run(["git", "rev-parse", "HEAD"])

        invoke.assert_called_once()
        sleep.assert_not_called()

    def test_transient_network_failures_stop_after_three_attempts(self) -> None:
        failed = subprocess.CompletedProcess(
            args=[], returncode=128, stdout="", stderr="curl 56 connection reset by peer"
        )
        with patch.object(MODULE.subprocess, "run", return_value=failed) as invoke, patch.object(
            MODULE.time, "sleep"
        ) as sleep:
            with self.assertRaisesRegex(RuntimeError, "curl 56"):
                MODULE.run(["git", "fetch", "origin", "main"])

        self.assertEqual(invoke.call_count, 3)
        self.assertEqual([call.args[0] for call in sleep.call_args_list], [0.75, 1.5])


if __name__ == "__main__":
    unittest.main()
