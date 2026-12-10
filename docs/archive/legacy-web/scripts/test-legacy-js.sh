#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

suites=(
  mt
  dashboard
  planner
  sleep
  habits
  workouts
  workout-ui
  workout-store
  backup
  static-assets
)

for suite in "${suites[@]}"; do
  test_file="tests/$suite.js"
  if [[ ! -f "$test_file" ]]; then
    echo "Missing required archived legacy regression suite: $test_file" >&2
    exit 1
  fi
  echo "::group::Legacy regression suite: $suite"
  node "$test_file"
  echo "::endgroup::"
done
