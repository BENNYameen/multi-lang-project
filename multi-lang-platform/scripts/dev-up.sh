#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT/docker"
echo "Starting stack from $(pwd) — first Kafka boot can take several minutes."
docker compose up --build "$@"
