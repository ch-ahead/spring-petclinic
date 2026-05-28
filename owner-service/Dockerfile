# Build stage
FROM openjdk:17-jdk-slim AS build

WORKDIR /app
COPY pom.xml .
COPY src ./src

# Copy Maven wrapper
COPY ../mvnw .
COPY ../.mvn ./.mvn

# Build the application
RUN ./mvnw clean package -DskipTests

# Runtime stage
FROM openjdk:17-jre-slim

WORKDIR /app

# Create non-root user
RUN groupadd -r ownerservice && useradd -r -g ownerservice ownerservice

# Copy the built jar
COPY --from=build /app/target/*.jar app.jar

# Change ownership
RUN chown ownerservice:ownerservice app.jar

# Switch to non-root user
USER ownerservice

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:8081/actuator/health || exit 1

# Expose port
EXPOSE 8081

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]