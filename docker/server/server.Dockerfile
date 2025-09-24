#
# conductor:server - Build Conductor Server
#
# ===========================================================================================================
# 0. Builder stage 1
# ===========================================================================================================
FROM openjdk:17-bullseye AS builder
#
LABEL maintainer="Orkes Wibisono <sony.wibisono@iconpln.co.id>"
#
COPY ../.. /conductor
WORKDIR /conductor
RUN apt-get update && apt-get install -y unzip git
RUN chmod +x gradlew

RUN ./gradlew conductor-server:build -x test

WORKDIR /server/build/libs
CMD ["ls", "-l"]


# ===========================================================================================================
# 2. Bin stage
# ===========================================================================================================
FROM alpine:3.19

LABEL maintainer="Orkes Wibisono <sony.wibisono@iconpln.co.id>"

RUN apk add openjdk17
RUN apk add nginx
RUN apk add curl

# Make app folders
RUN mkdir -p /app/config /app/logs /app/libs

# Copy the compiled output to new image
COPY docker/server/bin /app
COPY docker/server/config /app/config
COPY signoz/opentelemetry-javaagent.jar /opt/opentelemetry-javaagent.jar

COPY --from=builder /conductor/*boot*.jar /app/libs/conductor-server.jar

# Copy compiled UI assets to nginx www directory
#WORKDIR /usr/share/nginx/html
#RUN rm -rf ./*
#COPY --from=ui-builder /conductor-ui/build/* .
#COPY nginx/nginx.conf /etc/nginx/http.d/default.conf

# Copy the files for the server into the app folders
RUN chmod +x /app/startup.sh

HEALTHCHECK --interval=60s --timeout=30s --retries=10 CMD curl -I -XGET http://localhost:8080/health || exit 1

CMD [ "/app/startup.sh" ]
ENTRYPOINT [ "/bin/sh"]
