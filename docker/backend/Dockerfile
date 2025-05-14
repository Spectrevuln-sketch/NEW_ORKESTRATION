# -------------------------------------------------------------------------------------------------------
# Stage 1: Build the Conductor Server using a full JDK
# -------------------------------------------------------------------------------------------------------
FROM openjdk:17-bullseye AS builder
LABEL maintainer="Orkes OSS <oss@orkes.io>"

# Set working directory
WORKDIR /conductor

# Copy only what's necessary for Gradle build (optional: split COPYs for caching)
COPY . .

# Stop any existing Gradle daemons, apply formatting, and build the project
RUN ./gradlew --stop && \
    ./gradlew spotlessApply && \
    ./gradlew build -x test

# -------------------------------------------------------------------------------------------------------
# Stage 2: Final runtime image with minimal footprint
# -------------------------------------------------------------------------------------------------------
FROM eclipse-temurin:17-alpine AS runtime
LABEL maintainer="Orkes OSS <oss@orkes.io>"

# Install only what is required
RUN apk add --no-cache curl nginx

# Create application structure
RUN mkdir -p /app/config /app/logs /app/libs

# Copy runtime artifacts
COPY docker/server/bin /app
COPY docker/server/config /app/config
COPY --from=builder /conductor/server/build/libs/*boot*.jar /app/libs/conductor-server.jar

# Ensure startup script is executable
RUN chmod +x /app/startup.sh

# Set health check endpoint
HEALTHCHECK --interval=60s --timeout=30s --retries=5 \
  CMD curl -f http://localhost:8080/health || exit 1

# Set working directory (optional)
WORKDIR /app

# Default startup
CMD ["/app/startup.sh"]
ENTRYPOINT ["/bin/sh"]
