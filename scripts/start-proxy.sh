#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "Starting proxy-api on http://localhost:8088 ..."
echo "If port 8088 is already in use, stop the existing process first."
mvn -pl proxy-api spring-boot:run
