#!/usr/bin/env bash
set -euo pipefail

# Always run from repo root (directory that contains pom.xml)
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$PROJECT_ROOT"

DB_URL="jdbc:mysql://localhost:3306/cbam?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
DB_USER="cbamUser"
DB_PASS="cbamPass"
CHANGELOG="src/main/resources/db/pre-migrations.yaml"

echo "Running Liquibase PRE migrations..."
echo "Project root: $PROJECT_ROOT"
echo "Changelog: $CHANGELOG"

mvn -DskipTests liquibase:update \
  -Dliquibase.changeLogFile="$CHANGELOG" \
  -Dliquibase.url="$DB_URL" \
  -Dliquibase.username="$DB_USER" \
  -Dliquibase.password="$DB_PASS"

echo "Pre-migrations completed successfully."