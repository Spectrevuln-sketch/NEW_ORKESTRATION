# Dockerfile.ui
FROM alpine:3.20 AS ui-builder
ARG YARN_OPTS

RUN apk add --update nodejs npm yarn

COPY . /conductor
WORKDIR /conductor/ui

ENV REACT_APP_MONACO_EDITOR_USING_CDN=false
ENV REACT_APP_ENABLE_ERRORS_INSPECTOR=true
RUN yarn ${YARN_OPTS} install && cp -r node_modules/monaco-editor public/ && yarn ${YARN_OPTS} build

# Final NGINX stage
FROM nginx:alpine

#RUN apk add openjdk17
RUN apk add nginx
RUN apk add curl

WORKDIR /usr/share/nginx/html
RUN rm -rf ./*
COPY --from=ui-builder /conductor/ui/build .
COPY --from=ui-builder /conductor/docker/server/nginx/nginx.conf /etc/nginx/http.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
