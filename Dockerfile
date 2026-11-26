
# Stage 1: Build the Spring Boot application
FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /app

COPY pom.xml .
COPY src ./src

# Run tests and package the application
RUN mvn -B clean package

# Stage 2: Run the application
FROM eclipse-temurin:21-jre-alpine

# Update Alpine packages to include security fixes
RUN apk update && apk upgrade --no-cache

WORKDIR /app

# Create a restricted non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy the application JAR from the builder stage
COPY --from=builder /app/target/*.jar app.jar

# Run as non-root user
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
