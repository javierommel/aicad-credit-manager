#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "Starting SonarQube Community Edition..."
docker compose -f docker-compose.sonar.yml up -d

echo ""
echo "SonarQube is starting (first boot may take 1-2 minutes)."
echo "  UI: http://127.0.0.1:9000"
echo "  Wait until UP: curl -s http://127.0.0.1:9000/api/system/status"
echo "  Default login: admin / admin (change password on first access)"
echo ""
echo "If the container fails to start on Linux, run once:"
echo "  sudo sysctl -w vm.max_map_count=524288"
echo ""
echo "After creating a project and token in the UI, run:"
echo "  SONAR_TOKEN=<token> ./scripts/sonar-scan.sh"
