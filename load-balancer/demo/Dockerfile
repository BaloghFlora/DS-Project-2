# --- STAGE 1: BUILD ---
# Use the same Maven image as your working example (Java 21)
FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

# Copy pom.xml and download dependencies first (caching optimization)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy the source code and build
COPY src ./src
RUN mvn clean package -DskipTests

# --- STAGE 2: RUNTIME ---
# Use the lightweight Alpine JRE (Java 21) to match the build stage
FROM eclipse-temurin:21-jre-alpine

# Set Timezone
ENV TZ=UTC
ENV CATALINA_OPTS="-Duser.timezone=UTC"

WORKDIR /app

# Copy the built JAR from the 'build' stage
ARG JAR_FILE=/app/target/*.jar
COPY --from=build ${JAR_FILE} app.jar

# Expose port 8080 (Standard Spring Boot port)
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]