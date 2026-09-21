#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if [[ -z "${SONAR_TOKEN:-}" ]]; then
  echo "Error: set SONAR_TOKEN (generate it in SonarQube → My Account → Security)."
  exit 1
fi

SONAR_HOST_URL="${SONAR_HOST_URL:-http://127.0.0.1:9000}"

if ! curl -sf "${SONAR_HOST_URL}/api/system/status" | grep -q '"status":"UP"'; then
  echo "Error: SonarQube is not UP at ${SONAR_HOST_URL}"
  echo "  Check: curl ${SONAR_HOST_URL}/api/system/status"
  echo "  Start: ./scripts/sonar-up.sh  (wait until status is UP)"
  exit 1
fi

echo "Running tests + JaCoCo + Sonar analysis against ${SONAR_HOST_URL}..."
# Nota: el plugin Gradle 6.x autentica con sonar.login (token de usuario squ_...), no sonar.token.
./gradlew test jacocoTestReport sonar \
  -Dsonar.host.url="${SONAR_HOST_URL}" \
  -Dsonar.login="${SONAR_TOKEN}"

echo ""
echo "Open ${SONAR_HOST_URL}/dashboard?id=aicad-credit-manager"
