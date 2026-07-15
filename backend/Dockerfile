# Build Stage
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copy pom.xml and resolve dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code (frontend files are already embedded in src/main/resources/static)
COPY src src

# Build production jar
RUN mvn clean package -DskipTests

# Runtime Stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Add a non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy built artifact
COPY --from=build --chown=spring:spring /app/target/*.jar app.jar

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
