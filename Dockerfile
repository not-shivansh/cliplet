# Build Stage
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copy pom.xml and resolve dependencies
COPY backend/pom.xml backend/
RUN mvn -f backend/pom.xml dependency:go-offline -B

# Copy source code and frontend assets (copied directly to Spring's static folder for production compilation)
COPY backend/src backend/src
COPY frontend backend/src/main/resources/static

# Build production jar
RUN mvn -f backend/pom.xml clean package -DskipTests

# Runtime Stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Add a non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy built artifact
COPY --from=build --chown=spring:spring /app/backend/target/*.jar app.jar

# Expose server port
EXPOSE 8080

# Environment variables setup defaults
ENV SPRING_PROFILES_ACTIVE=prod
ENV DB_HOST=postgres
ENV DB_PORT=5432
ENV DB_NAME=cliplet
ENV DB_USERNAME=postgres
ENV DB_PASSWORD=postgres
ENV LOG_LEVEL=INFO

# Run application
ENTRYPOINT ["java", "-XX:+UseG1GC", "-jar", "app.jar"]
