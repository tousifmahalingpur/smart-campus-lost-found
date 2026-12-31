# Multi-stage Dockerfile for deploying Smart Campus (Jakarta Servlet 6.0 / Tomcat 10.1)
# Supports BOTH:
#   1. Local/ephemeral demo mode (embedded low-memory MariaDB if SMART_CAMPUS_DB_URL is unset)
#   2. Persistent deployments using external MySQL (when SMART_CAMPUS_DB_URL / USER / PASSWORD are provided)

# Stage 1: Build the WAR package with Maven + JDK 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B package -DskipTests

# Stage 2: Run on Apache Tomcat 10.1 (JDK 17) with optional embedded MariaDB
FROM tomcat:10.1-jdk17

# Install lightweight MariaDB (MySQL-compatible) for zero-config free cloud hosting
RUN apt-get update \
    && apt-get install -y --no-install-recommends mariadb-server mariadb-client \
    && rm -rf /var/lib/apt/lists/*

# Remove default Tomcat sample apps
RUN rm -rf /usr/local/tomcat/webapps/*

# Deploy as ROOT.war so the app serves cleanly at "/"
COPY --from=build /app/target/smart-campus.war /usr/local/tomcat/webapps/ROOT.war

# Copy database initialization script and entrypoint
COPY database/smart_campus_db.sql /app/init/smart_campus_db.sql
COPY docker-entrypoint.sh /app/docker-entrypoint.sh
RUN sed -i 's/\r$//' /app/docker-entrypoint.sh && chmod +x /app/docker-entrypoint.sh

# Create writable uploads directory
RUN mkdir -p /app/uploads
ENV SMART_CAMPUS_UPLOAD_DIR=/app/uploads

EXPOSE 8080

CMD ["/app/docker-entrypoint.sh"]
