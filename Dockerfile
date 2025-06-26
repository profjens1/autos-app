# syntax=docker/dockerfile:1

# Build stage
FROM eclipse-temurin:21-jdk-alpine as build

WORKDIR /app

# Copy only the JAR file
COPY target/*.jar app.jar

# Optional: Verify the JAR if needed
# RUN java -jar app.jar --version

# Runtime stage — slim, secure base
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy the JAR from build stage
COPY --from=build /app/app.jar app.jar

# Expose the port used by Spring Boot
EXPOSE 8081

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
