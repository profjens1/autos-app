#!/bin/bash

# how to use!
# 1. Make it executable: --> chmod +x deploy-autos.sh
# 2.  run it ./deploy-autos.sh

set -euo pipefail

### === CONFIGURATION ===
APP_NAME="autos-app"
DOCKER_IMAGE="${APP_NAME}:latest"
TARGET_PLATFORM="linux/amd64"

REMOTE_USER="profjens"
REMOTE_HOST="js-fb5.w-hs.de"
REMOTE_DIR="~/autos-app-deploy"
ARCHIVE_NAME="autos-app-deploy.tar.gz"

REMOTE_APP_CONTAINER_NAME="autos-app-deploy_app_1"
HEALTHCHECK_URL="http://js-fb5.w-hs.de:2042/app/actuator/health"
PROMETHEUS_URL="http://localhost:2043"
GRAFANA_URL="http://localhost:2046"

INCLUDE_FILES=(
  "docker-compose.yml"
  ".env"
  "grafana"
  "prometheus.yml"
)

### === FUNCTIONS ===

log() {
  echo -e "\n==> $1"
}

fail() {
  echo "❌ $1"
  exit 1
}

### === BUILD DOCKER IMAGE ===
log "Building Spring Boot JAR..."
mvn clean package -DskipTests

log "Building Docker image for ${TARGET_PLATFORM}..."
docker buildx build --platform "$TARGET_PLATFORM" -t "$DOCKER_IMAGE" --load .

### === SAVE DOCKER IMAGE LOCALLY ===

log "Saving Docker image to TAR..."
docker save "$DOCKER_IMAGE" -o "${APP_NAME}.tar"

### === CREATE CLEAN DEPLOYMENT PACKAGE ===

TMPDIR=$(mktemp -d)
log "Creating clean deployment package in $TMPDIR..."

cp "${APP_NAME}.tar" "$TMPDIR/"

for item in "${INCLUDE_FILES[@]}"; do
  [ -e "$item" ] || fail "Missing deployment item: $item"
  cp -R "$item" "$TMPDIR/"
done

log "Archiving deployment package..."
tar --exclude='._*' --exclude='.DS_Store' --disable-copyfile -czf "$ARCHIVE_NAME" -C "$TMPDIR" .

### === COPY PACKAGE TO REMOTE ===

log "Copying deployment package to server..."
rsync -avz "$ARCHIVE_NAME" "${REMOTE_USER}@${REMOTE_HOST}:${REMOTE_DIR}/"

### === DEPLOY ON REMOTE SERVER ===

log "Deploying on remote server..."

REMOTE_LOG=$(mktemp)
ssh "${REMOTE_USER}@${REMOTE_HOST}" bash -s <<EOF | tee "$REMOTE_LOG"
  set -e
  cd ~/autos-app-deploy

  echo "==> Unpacking deployment package..."
  tar --no-same-owner -xzf autos-app-deploy.tar.gz

  echo "🛡️ Backup Datenbank vor Neustart..."
  # WICHTIG: </dev/null bei jedem Befehl, der stdin liest.
  # Das Remote-Skript kommt selbst ueber stdin ("bash -s <<EOF"); ohne die
  # Umleitung frisst "docker compose exec" den Rest des Skripts auf und
  # der Deploy bricht lautlos mit Exit-Code 0 ab.
  docker compose ps db >/dev/null 2>&1 </dev/null && \
  docker compose exec -T db pg_dump -U postgres autosdb > ~/autosdb_backup_$(date +%F_%H-%M).sql </dev/null || \
  echo "⚠️ Backup übersprungen (DB nicht bereit)"


  echo "==> Loading Docker image..."
  docker load -i autos-app.tar

  echo "==> Restarting containers..."
  ### so bleibt die datenbasis erhalten! Wenn sie gelöscht werden soll muss --volumes stehen!
  docker-compose down
  docker-compose up -d

  echo "==> Waiting for app container to stabilize..."
  sleep 10

  echo "📄 Letzte Logs:"
    docker logs --tail 50 ${REMOTE_APP_CONTAINER_NAME} </dev/null || echo "⚠️ Keine Logs gefunden."

    echo "✅ Healthcheck App:"
    curl --fail --silent "${HEALTHCHECK_URL}" </dev/null || echo "⚠️ App nicht erreichbar"

    echo "✅ Healthcheck Prometheus:"
    curl --fail --silent "${PROMETHEUS_URL}" </dev/null || echo "⚠️ Prometheus nicht erreichbar"

    echo "✅ Healthcheck Grafana:"
    curl --fail --silent "${GRAFANA_URL}" </dev/null || echo "⚠️ Grafana nicht erreichbar"

  # Muss die letzte Zeile sein: beweist, dass das Remote-Skript vollstaendig lief.
  echo "__REMOTE_DEPLOY_COMPLETE__"
EOF

### === VERIFY REMOTE RUN COMPLETED ===
if ! grep -q "__REMOTE_DEPLOY_COMPLETE__" "$REMOTE_LOG"; then
  rm -f "$REMOTE_LOG"
  fail "Remote-Skript wurde vorzeitig beendet - Deployment NICHT vollstaendig.
     Haeufigste Ursache: ein Befehl im Remote-Block liest stdin und frisst
     den Rest des Skripts. Jeder solche Befehl braucht </dev/null."
fi
rm -f "$REMOTE_LOG"

  ### === CLEANUP ===
  log "Bereinige temporäre Dateien..."
  rm -rf "$TMPDIR" "$ARCHIVE_NAME" "${APP_NAME}.tar"

  log "✅ Deployment abgeschlossen."
