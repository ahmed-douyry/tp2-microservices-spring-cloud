#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
for file in .run/*.pid; do
 [[ -f "$file" ]] || continue
 kill "$(cat "$file")" 2>/dev/null || true
 rm "$file"
done
