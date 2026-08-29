#!/bin/bash

# Defaults
CONTAINER_NAME="autos-app-clean-db-1"
DB_USER="postgres"
DUMP_FILE=""
DATABASE_NAME=""

# Help message
usage() {
  echo "Usage: $0 --file <SQL_BAK_FILE> --db <DATABASE_NAME>"
  exit 1
}

# Parse flags
while [[ "$#" -gt 0 ]]; do
  case $1 in
    --file) DUMP_FILE="$2"; shift ;;
    --db) DATABASE_NAME="$2"; shift ;;
    *) echo "❌ Unknown parameter passed: $1"; usage ;;
  esac
  shift
done

# Validate inputs
if [[ -z "$DUMP_FILE" || -z "$DATABASE_NAME" ]]; then
  echo "❌ Missing required arguments."
  usage
fi

if [[ ! -f "$DUMP_FILE" ]]; then
  echo "❌ File not found: $DUMP_FILE"
  exit 1
fi

TARGET_FILE="/tmp/$(basename "$DUMP_FILE")"

echo "📦 Copying $DUMP_FILE into container $CONTAINER_NAME..."
docker cp "$DUMP_FILE" "$CONTAINER_NAME:$TARGET_FILE"

echo "🔍 Checking for role 'profjens'..."
docker exec "$CONTAINER_NAME" psql -U "$DB_USER" -d "$DATABASE_NAME" -tc "SELECT 1 FROM pg_roles WHERE rolname='profjens'" | grep -q 1

if [ $? -ne 0 ]; then
  echo "🛠️ Role 'profjens' not found. Creating..."
  docker exec "$CONTAINER_NAME" psql -U "$DB_USER" -d "$DATABASE_NAME" -c "CREATE ROLE profjens LOGIN PASSWORD 'secret';"
else
  echo "✅ Role 'profjens' exists."
fi

echo "🧠 Importing into database '$DATABASE_NAME'..."
docker exec -i "$CONTAINER_NAME" psql -U "$DB_USER" -d "$DATABASE_NAME" -f "$TARGET_FILE"

echo "🔑 Granting permissions to 'profjens'..."
docker exec "$CONTAINER_NAME" psql -U "$DB_USER" -d "$DATABASE_NAME" -c "GRANT ALL ON SCHEMA public TO profjens;"
docker exec "$CONTAINER_NAME" psql -U "$DB_USER" -d "$DATABASE_NAME" -c "GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO profjens;"

echo "🎉 Import and grant process complete."
