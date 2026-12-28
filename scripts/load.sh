#!/usr/bin/env bash
set -euo pipefail
BASE_URL="${BASE_URL:-http://localhost:8080}"
for i in $(seq 1 "${1:-30}"); do
    curl -fsS "$BASE_URL/process?delayMs=$((100+i%5*100))"
    printf '\n'
done
