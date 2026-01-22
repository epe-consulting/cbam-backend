#!/usr/bin/env bash
set -euo pipefail

# ----------------------------
# Defaults (local dev)
# ----------------------------
DB_HOST="localhost"
DB_PORT="3306"
DB_NAME="railway"
DB_USER="cbamUser"
DB_PASS="cbamPass"

CHANGELOG="src/main/resources/db/post-migrations.yaml"

# ----------------------------
# Parse arguments
# ----------------------------
while [[ $# -gt 0 ]]; do
  case "$1" in
    --db-host)
      DB_HOST="$2"
      shift 2
      ;;
    --db-port)
      DB_PORT="$2"
      shift 2
      ;;
    --db-user)
      DB_USER="$2"
      shift 2
      ;;
    --db-pass)
      DB_PASS="$2"
      shift 2
      ;;
    *)
      echo "❌ Unknown argument: $1"
      echo "Usage:"
      echo "  $0 [--db-host HOST] [--db-port PORT] [--db-user USER] [--db-pass PASS]"
      exit 1
      ;;
  esac
done

# ----------------------------
# Resolve project root
# ----------------------------
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$PROJECT_ROOT"

DB_URL="jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"

# ----------------------------
# Run Liquibase
# ----------------------------
echo "Running Liquibase POST migrations..."
echo "Project root : $PROJECT_ROOT"
echo "DB host      : $DB_HOST"
echo "DB port      : $DB_PORT"
echo "DB user      : $DB_USER"
echo "Changelog    : $CHANGELOG"

mvn -DskipTests liquibase:update \
  -Dliquibase.changeLogFile="$CHANGELOG" \
  -Dliquibase.url="$DB_URL" \
  -Dliquibase.username="$DB_USER" \
  -Dliquibase.password="$DB_PASS"

echo "Post-migrations completed successfully."