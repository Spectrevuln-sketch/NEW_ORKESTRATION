#
# conductor:server - Build Conductor Server
#
# ===========================================================================================================
# 0. Builder stage 1
# ===========================================================================================================
FROM public.ecr.aws/docker/library/openjdk:17-bullseye AS builder
COPY ../.. /conductor
WORKDIR /conductor
RUN apt-get update && apt-get install -y unzip git
RUN chmod +x gradlew

RUN ./gradlew conductor-server:build -x test

WORKDIR /conductor/server/build/libs
CMD ["ls", "-l"]



#===========================================================================================================
# 1. Builder stage 2
# ===========================================================================================================
#FROM alpine:3.20 AS ui-builder
#ARG YARN_OPTS
#
#LABEL maintainer="Orkes OSS <oss@orkes.io>"
#
## Install dependencies
#RUN apk add --update nodejs npm yarn
#
#COPY --from=builder /conductor/ui /conductor/ui
#WORKDIR /conductor/ui
#
## Include monaco sources into bundle (instead of using CDN)
#ENV REACT_APP_MONACO_EDITOR_USING_CDN=false
#ENV REACT_APP_ENABLE_ERRORS_INSPECTOR=true
#RUN rm -rf package-lock.json
#RUN npm cache clean --force
#RUN yarn ${YARN_OPTS} install \
#    && yarn add -D typescript @types/node @types/react @types/react-dom \
#    && cp -r node_modules/monaco-editor public/ \
#    && yarn ${YARN_OPTS} build
#RUN ls -ltr
#RUN echo "Done building UI"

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

# Copy compiled UI assets to nginx www directory
WORKDIR /usr/share/nginx/html
RUN rm -rf ./*
#COPY --from=ui-builder /conductor/ui/build .
COPY --from=builder /conductor/docker/server/nginx/nginx.conf /etc/nginx/http.d/default.conf

# Copy the files for the server into the app folders
RUN chmod +x /app/startup.sh

HEALTHCHECK --interval=60s --timeout=30s --retries=10 CMD curl -I -XGET http://localhost:8080/health || exit 1

CMD [ "/app/startup.sh" ]
ENTRYPOINT [ "/bin/sh"]
