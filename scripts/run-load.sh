#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"
source "${ROOT_DIR}/scripts/perf-env.sh"

SIMULATION_CLASS="${1:-com.example.perf.ProxyApiSimulation}"

echo "Checking proxy at ${PERF_BASE_URL}/health ..."
if ! curl -sf "${PERF_BASE_URL}/health" >/dev/null; then
  echo "Proxy is not reachable at ${PERF_BASE_URL}."
  echo "Start it first with: ./scripts/start-proxy.sh"
  exit 1
fi

echo "Running Gatling load test (${SIMULATION_CLASS}) ..."
mvn -pl gatling-harness gatling:test \
  -Dgatling.simulationClass="${SIMULATION_CLASS}"

REPORT_DIR="$(ls -td gatling-harness/target/gatling/*/ 2>/dev/null | head -1)"
if [[ -n "${REPORT_DIR}" && -f "${REPORT_DIR}index.html" ]]; then
  echo ""
  echo "Gatling report:"
  echo "  file://${ROOT_DIR}/${REPORT_DIR}index.html"
fi
