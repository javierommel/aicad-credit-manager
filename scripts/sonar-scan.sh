#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if [[ -z "${SONAR_TOKEN:-}" ]]; then
  echo "Error: set SONAR_TOKEN (generate it in SonarQube → My Account → Security)."
  exit 1
fi

SONAR_HOST_URL="${SONAR_HOST_URL:-http://localhost:9000}"

echo "Running tests + JaCoCo + Sonar analysis against ${SONAR_HOST_URL}..."
./gradlew test jacocoTestReport sonar \
  -Dsonar.host.url="${SONAR_HOST_URL}" \
  -Dsonar.token="${SONAR_TOKEN}"

echo ""
echo "Open ${SONAR_HOST_URL}/dashboard?id=aicad-credit-manager"
