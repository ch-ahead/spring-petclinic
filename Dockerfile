# Multi-stage Dockerfile for Spring PetClinic with security hardening
# Build stage
FROM maven:3.9.6-eclipse-temurin-17-alpine AS build

# Set working directory
WORKDIR /app

# Copy Maven wrapper and pom.xml first for better layer caching
COPY mvnw mvnw.cmd pom.xml ./
COPY .mvn .mvn

# Make mvnw executable
RUN chmod +x mvnw

# Download dependencies (this layer will be cached if pom.xml doesn't change)
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src src

# Build the application
RUN ./mvnw clean package -DskipTests -B && \
    mv target/*.jar app.jar

# Runtime stage using distroless image for security
FROM gcr.io/distroless/java17-debian11:nonroot

# Set labels for better maintainability
LABEL maintainer="Spring PetClinic Team" \
      description="Spring PetClinic application with security hardening" \
      version="1.0"

# Create application directory and copy JAR with proper ownership
WORKDIR /app
COPY --from=build --chown=nonroot:nonroot /app/app.jar app.jar

# Switch to non-root user for security
USER nonroot

# Expose port 8080
EXPOSE 8080

# Set JVM options optimized for container environment
ENV JAVA_OPTS="-Xmx512m -Xms256m -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -XX:+UnlockExperimentalVMOptions -XX:+UseCGroupMemoryLimitForHeap"

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD java -cp app.jar org.springframework.boot.loader.JarLauncher --spring.profiles.active=actuator || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]