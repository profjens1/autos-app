# syntax=docker/dockerfile:1

# Build stage
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

COPY target/*.jar app.jar

# Runtime stage — slim, secure base
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=build /app/app.jar app.jar

# Spring Boot lauscht auf dem Standard-Port 8080 (server.port ist nirgends gesetzt).
# Das Port-Mapping nach aussen macht docker-compose.yml.
EXPOSE 8080

# Konfiguration kommt aus application-docker.properties (Profil "docker", im JAR)
# plus den SPRING_*-Umgebungsvariablen aus docker-compose.yml / .env.
# Kein Kopieren von application.properties ins Image: die enthaelt localhost
# als Datenbank-Host und wuerde im Container ins Leere zeigen.
ENTRYPOINT ["java", "-jar", "app.jar"]
