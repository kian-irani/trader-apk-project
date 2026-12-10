#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
shopt -s nullglob
files=("$ROOT"/android-assets/*.js "$ROOT"/tests/*.js)
if (("${#files[@]}" == 0)); then
  echo "No archived legacy JavaScript files found to validate." >&2
  exit 1
fi

for file in "${files[@]}"; do
  echo "Checking archived JavaScript syntax: $file"
  node --check "$file"
done
