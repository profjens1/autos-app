# Deployment – autos-app

Diese Datei beschreibt das manuelle Deployment der **autos-app**
auf den Server **js-fb5.w-hs.de** mittels Docker.

---

## 📦 Überblick

Das Deployment erfolgt **nicht automatisch (kein CI/CD)**, sondern bewusst
manuell über ein lokales Skript:


# Deployment – autos-app

Diese Datei beschreibt das manuelle Deployment der **autos-app**
auf den Server **js-fb5.w-hs.de** mittels Docker.

---

## 📦 Überblick

Das Deployment erfolgt **nicht automatisch (kein CI/CD)**, sondern bewusst
manuell über ein lokales Skript:

deploy-autos.sh


Das Skript:
- baut das Projekt (Maven)
- erzeugt ein Docker-Image
- verpackt das Image als Deployment-Archiv
- überträgt es auf den Server
- startet die Docker-Container neu

---

## 🚀 Deployment ausführen

### 1️⃣ Lokal bauen & deployen

```bash
./deploy-autos.sh

Falls das skript nict ausführbar ist:
chmod +x deploy-autos.sh

Das mit das execute-Bit nicht verloren geht
svn propset svn:executable ON deploy-autos.sh
svn commit -m "Set executable flag for deploy script"


🛡️ Sicherheitsregeln (WICHTIG)
Die Datei deploy-autos.sh darf ins SVN, ABER:
❌ Darf NICHT enthalten sein
Passwörter
Tokens / API-Keys
Private SSH-Keys
Zertifikate
host-spezifische absolute Pfade
(z. B. /Users/jens/..., /home/profjens/...)
✅ Erlaubt
relative Pfade
Platzhalter / Umgebungsvariablen
Docker- & Maven-Kommandos
Logging & Statusausgaben
🐳 Docker-Setup (Server)
Auf dem Server laufen u. a. folgende Container:
Container	Zweck	Port
autos-app	Spring Boot App	8081 → 8080
postgres	Datenbank	2040
pgadmin	DB-UI	2041
prometheus	Monitoring	2043
grafana	Dashboards	2044
node-exporter	Systemmetriken	2045
Prüfen:
docker ps
🩺 Healthcheck
Die App läuft mit Context-Path /app.
Lokal auf dem Server:
curl http://localhost:8081/app/actuator/health
Erwartete Antwort:
{"status":"UP"}
Falls nicht erreichbar:
docker logs autos-app-deploy_app_1
logs/autos-app.log
logs/autos-error.log
⚙️ Wichtige Konfiguration
application.properties (relevant)
server.servlet.context-path=/app

management.endpoints.web.base-path=/actuator
management.endpoints.web.exposure.include=health,info,prometheus
management.endpoint.health.show-details=always
🔐 Security-Hinweis
In SecurityConfig.java sind Actuator-Endpunkte explizit freigegeben:
.requestMatchers("/app/actuator/health", "/app/actuator/info").permitAll()
⚠️ Änderungen an SecurityConfig immer lokal testen, bevor deployt wird.
🧹 Was NICHT ins SVN gehört
Diese Dateien/Ordner dürfen niemals committed werden:
target/
logs/*.log
autos-app.tar
autos-app-deploy.tar.gz
.idea/workspace.xml
.idea/dataSources*
Empfohlen: .svnignore setzen.
🧠 Philosophie
Deployment ist bewusst manuell
Kein automatisches Push-to-Prod
Maximale Transparenz
Minimale Magie
✍️ Letzte erfolgreiche Prüfung
Datum: ____________
Version / Commit: ____________
Getestet von: ____________

---

## ✅ Danach ins SVN aufnehmen

```bash
svn add docs/DEPLOY.md
svn commit -m "Add DEPLOY.md with documented manual deployment process"
