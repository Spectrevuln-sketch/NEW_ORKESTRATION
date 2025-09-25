#!/bin/sh

echo "Starting Conductor server"

# Start nginx if it's available
if command -v nginx >/dev/null 2>&1; then
  echo "Running Nginx in background"
  nginx
else
  echo "Nginx not found. Skipping Nginx startup."
fi

# Set working directory
cd /app/libs || exit 1

# Set configuration file path
echo "Property file: $CONFIG_PROP"
if [ -z "$CONFIG_PROP" ]; then
  echo "Using default configuration file"
  config_file="/app/config/config.properties"
else
  echo "Using custom configuration file: $CONFIG_PROP"
  config_file="/app/config/$CONFIG_PROP"
fi

echo "Using Java options: $JAVA_OPTS"

# Check if Java is installed
if ! command -v java >/dev/null 2>&1; then
  echo "ERROR: Java not found. Please install Java in the image."
  exit 1
fi


# Start the Conductor server
exec java $JAVA_OPTS -javaagent:/opt/opentelemetry-javaagent.jar -Dotel.exporter.otlp.endpoint=http://10.14.211.187:4318 -Dotel.resource.attributes=service.name=CONDUCOTR-OPT -DCONDUCTOR_CONFIG_FILE="$config_file" -jar /app/libs/conductor-server.jar 2>&1 | tee -a /app/logs/server.log
