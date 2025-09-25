#
# conductor:server - Build Conductor Server
#
# ===========================================================================================================
# 0. Builder stage 1
# ===========================================================================================================
FROM openjdk:17-bullseye AS builder
COPY ../.. /conductor
WORKDIR /conductor
RUN apt-get update && apt-get install -y unzip git
RUN chmod +x gradlew

RUN ./gradlew conductor-server:build -x test

WORKDIR /conductor/server/build/libs
CMD ["ls", "-l"]

#
#===========================================================================================================
# 2. Bin stage
# ===========================================================================================================
FROM alpine:3.19


RUN apk add openjdk17
RUN apk add nginx
RUN apk add curl

# Make app folders
RUN mkdir -p /app/config /app/logs /app/libs

# Copy the compiled output to new image
COPY docker/server/bin /app
COPY docker/server/config /app/config
COPY signoz/opentelemetry-javaagent.jar /opt/opentelemetry-javaagent.jar

COPY --from=builder /conductor/server/build/libs/*boot*.jar /app/libs/conductor-server.jar

# Copy the files for the server into the app folders
RUN chmod +x /app/startup.sh

HEALTHCHECK --interval=60s --timeout=30s --retries=10 CMD curl -I -XGET http://localhost:8080/health || exit 1

CMD [ "/app/startup.sh" ]
ENTRYPOINT [ "/bin/sh"]
