#!/usr/bin/env bash
set -euo pipefail

shopt -s nullglob
files=(app/src/main/assets/*.js tests/*.js)
if (("${#files[@]}" == 0)); then
  echo "No legacy JavaScript files found to validate." >&2
  exit 1
fi

for file in "${files[@]}"; do
  echo "Checking JavaScript syntax: $file"
  node --check "$file"
done
