# Multi-stage Dockerfile for deploying Smart Campus (Jakarta Servlet 6.0 / Tomcat 10.1)
# Works out-of-the-box on Render, Railway, Fly.io, and local Docker.

# Stage 1: Build the WAR package with Maven + JDK 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B package -DskipTests

# Stage 2: Run on Apache Tomcat 10.1 (JDK 17)
FROM tomcat:10.1-jdk17

# Remove default Tomcat sample apps
RUN rm -rf /usr/local/tomcat/webapps/*

# Deploy as ROOT.war so the app serves cleanly at "/"
COPY --from=build /app/target/smart-campus.war /usr/local/tomcat/webapps/ROOT.war

# Create persistent/writable uploads directory
RUN mkdir -p /app/uploads
ENV SMART_CAMPUS_UPLOAD_DIR=/app/uploads

EXPOSE 8080

# Support dynamic $PORT injected by cloud hosts (Render, Railway, Fly.io)
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/g\" /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
