#!/bin/sh

# ---------------------------------------------------------------------------------------------------
# Conductor Server Startup Script
# ---------------------------------------------------------------------------------------------------
# License: Apache 2.0 (2023)
# ---------------------------------------------------------------------------------------------------

set -e  # Exit immediately if a command exits with a non-zero status

echo "[INFO] Starting Conductor server..."

# Start NGINX in the background
echo "[INFO] Launching NGINX..."
nginx

# Define working directory
cd /app/libs || exit 1

# Determine config file path
CONFIG_PATH="/app/config/${CONFIG_PROP:-config.properties}"
echo "[INFO] Using config file: $CONFIG_PATH"

# Display JAVA options
echo "[INFO] Using JAVA_OPTS: $JAVA_OPTS"

# Start the Conductor server
exec java $JAVA_OPTS -javaagent:/opt/opentelemetry-javaagent.jar -Dotel.exporter.otlp.endpoint=http://10.14.211.187:4318 -Dotel.resource.attributes=service.name=CONDUCOTR-OPT -DCONDUCTOR_CONFIG_FILE="$CONFIG_PATH" -jar conductor-server.jar \
  2>&1 | tee -a /app/logs/server.log
