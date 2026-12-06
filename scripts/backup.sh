#!/usr/bin/env bash
# Daily PostgreSQL backup for WebCarCRM (pg_dump, custom format, gzip-compressed by pg_dump).
#
# Cron example (every day at 03:00):
#   0 3 * * * /opt/webcarcrm/scripts/backup.sh >> /var/log/webcarcrm-backup.log 2>&1
#
# Settings (environment variables, defaults match application.yml):
#   DB_HOST=localhost  DB_PORT=5432  DB_NAME=webcarcrm  DB_USER=webcarcrm  DB_PASSWORD=webcarcrm
#   BACKUP_DIR=./backups          where dumps are written
#   BACKUP_KEEP_DAYS=14           dumps older than this are deleted
#   BACKUP_DOCKER_CONTAINER=      set to e.g. webcarcrm-db to run pg_dump inside that Docker container
#
# Restore:  pg_restore --clean --if-exists -d webcarcrm backups/webcarcrm_YYYY-MM-DD_HH-MM-SS.dump
set -euo pipefail

DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-webcarcrm}"
DB_USER="${DB_USER:-webcarcrm}"
export PGPASSWORD="${DB_PASSWORD:-webcarcrm}"
BACKUP_DIR="${BACKUP_DIR:-$(dirname "$0")/../backups}"
BACKUP_KEEP_DAYS="${BACKUP_KEEP_DAYS:-14}"
BACKUP_DOCKER_CONTAINER="${BACKUP_DOCKER_CONTAINER:-}"

mkdir -p "$BACKUP_DIR"
FILE="$BACKUP_DIR/${DB_NAME}_$(date +%Y-%m-%d_%H-%M-%S).dump"
TMP="$FILE.part"
trap 'rm -f "$TMP"' EXIT

echo "$(date '+%F %T') backup started -> $FILE"
if [ -n "$BACKUP_DOCKER_CONTAINER" ]; then
  docker exec -e PGPASSWORD "$BACKUP_DOCKER_CONTAINER" \
    pg_dump -U "$DB_USER" -d "$DB_NAME" --format=custom > "$TMP"
else
  pg_dump -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" --format=custom -f "$TMP"
fi
mv "$TMP" "$FILE"

# Remove old dumps (only files created by this script).
find "$BACKUP_DIR" -name "${DB_NAME}_*.dump" -type f -mtime "+$BACKUP_KEEP_DAYS" -delete
echo "$(date '+%F %T') backup finished ($(du -h "$FILE" | cut -f1))"
