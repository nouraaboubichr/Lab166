#!/usr/bin/env bash
# Lancer l'application et la supervision avant ce test.
set -euo pipefail
BASE_URL="${BASE_URL:-http://localhost:8080}"
PROM_URL="${PROM_URL:-http://localhost:9090}"
GRAF_URL="${GRAF_URL:-http://localhost:3000}"
curl -fsS "$BASE_URL/actuator/health" | grep -q '"UP"'
curl -fsS "$BASE_URL/process"
curl -fsS "$BASE_URL/actuator/prometheus" | grep 'custom_requests_count_total' 
curl -fsSG "$PROM_URL/api/v1/query" --data-urlencode 'query=up{job="spring-boot-app"}'
printf '\n'
curl -fsS "$GRAF_URL/api/health"
printf '\n'
