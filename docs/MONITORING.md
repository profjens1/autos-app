# Monitoring – autos-app

Dieses Dokument beschreibt das **Monitoring-Setup** der autos-app
auf dem Server **js-fb5.w-hs.de** mit **Prometheus & Grafana**.

---

## 🧩 Überblick

Das Monitoring basiert auf:

- **Spring Boot Actuator**
- **Micrometer**
- **Prometheus**
- **Grafana**
- **Node Exporter**

Alle Komponenten laufen **dockerisiert**.

---

## 🧭 Architektur

```text
autos-app (Spring Boot)
 └─ /app/actuator/prometheus
       ↓
Prometheus
       ↓
Grafana Dashboards


🐳 Laufende Container
Dienst	Container	Port
App	autos-app-deploy_app_1	8081
Prometheus	autos-app-deploy_prometheus_1	2043
Grafana	autos-app-deploy_grafana_1	2044
Node Exporter	autos-app-deploy_node-exporter_1	2045
Prüfen:
docker ps
❤️ Healthchecks
App (lokal auf Server)
curl http://localhost:8081/app/actuator/health
Erwartet:
{"status":"UP"}
Prometheus
curl http://localhost:2043
Grafana
curl http://localhost:2044
📊 Prometheus
Konfiguration (prometheus.yml)
scrape_configs:
  - job_name: 'spring-boot'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['app:8081']
⚠️ Wichtig:
Context-Path /app ist NICHT Teil des metrics_path
Prometheus läuft im selben Docker-Netzwerk
📈 Grafana
Zugriff
http://js-fb5.w-hs.de:2044
Provisionierung
Dashboards werden automatisch geladen aus:
grafana/
├── dashboards/
│   └── jvm-micrometer.json
├── provisioning/
│   └── datasources/
⚠️ Änderungen an Dashboards immer exportieren & versionieren.
📌 Standard-Dashboard
JVM (Micrometer) zeigt u. a.:
Heap / Non-Heap
CPU Usage
Threads
GC Pausen
File Descriptors
Restart Detection
Log-Level Events
🔔 Alerts (optional)
Aktuell keine Alertmanager-Regeln aktiv.
Empfohlene Kandidaten:
JVM Heap > 90 %
App Restart
Health != UP
CPU dauerhaft > 80 %
🧠 Troubleshooting
Keine Metriken sichtbar
/app/actuator/prometheus erreichbar?
Micrometer-Dependency vorhanden?
falscher Port im prometheus.yml?
Grafana leer
Datasource korrekt provisioniert?
Prometheus erreichbar?
Richtiger application-Label gewählt?
🧹 Pflege
Alte Dashboards regelmäßig entfernen
Metrics-Namen bei Spring Boot Upgrades prüfen
JVM-Version & GC beobachten
✍️ Letzte Prüfung
Datum: ____________
Getestet von: ____________
Bemerkungen: ____________

---

# 📄 `docs/ROLLBACK.md`

```markdown
# Rollback – autos-app

Dieses Dokument beschreibt das **sichere Zurückrollen**
eines fehlerhaften Deployments der autos-app.

---

## 🧭 Grundprinzip

Das Deployment ist:
- **zustandslos** (App)
- **zustandsbehaftet** (Postgres via Volume)

➡️ **Rollback betrifft primär die App**, nicht die Datenbank.

---

## 🛑 Wann ein Rollback?

- App startet nicht
- Healthcheck schlägt fehl
- Security blockiert Zugriffe
- Datenbankmigration fehlerhaft
- Kritischer Bug nach Deployment

---

## 🐳 Aktuelle Images prüfen

```bash
docker images autos-app
Beispiel:
autos-app   latest        37b5535ac9c1
autos-app   previous      3e009e40f320
🔁 Rollback-Variante A – Docker Image (empfohlen)
1️⃣ Alten Image-Hash identifizieren
docker images autos-app
2️⃣ docker-compose.yml anpassen
services:
  app:
    image: autos-app:<IMAGE_ID>
3️⃣ Container neu starten
docker-compose down
docker-compose up -d
🔁 Rollback-Variante B – TAR-Backup
Falls ein älteres Image-Archiv vorhanden ist:
docker load -i autos-app-YYYY-MM-DD.tar
docker-compose up -d
🗄️ Datenbank-Rollback (Achtung!)
⚠️ Nur im Notfall
Backup liegt unter:
~/autosdb_backup_YYYY-MM-DD_HH-MM.sql
Restore:
docker exec -i autos-app-deploy_db_1 \
  psql -U postgres autosdb < autosdb_backup_YYYY-MM-DD.sql
❗ Achtung:
Überschreibt den aktuellen Stand
Downtime erforderlich
🩺 Nach dem Rollback prüfen
docker ps
curl http://localhost:8081/app/actuator/health
Logs:
docker logs autos-app-deploy_app_1
🧠 Lessons Learned (ausfüllen!)
Ursache:
Betroffene Version:
Fix:
Prävention:
🧘 Philosophie
Lieber schnell zurückrollen
als lange debuggen auf Prod
Rollback ist kein Fehler –
sondern Teil eines sauberen Betriebs.
✍️ Letzter Rollback
Datum: ____________
Version zurückgerollt auf: ____________
Durchgeführt von: ____________

---

## ✅ SVN aufnehmen

```bash
svn add docs/MONITORING.md docs/ROLLBACK.md
svn commit -m "Add monitoring and rollback documentation"