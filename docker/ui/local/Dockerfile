# ============== UI BUILDER ==============
FROM node:20-alpine AS builder
#LABEL maintainer="Orkes OSS <oss@orkes.io>"
MAINTAINER Orkes Inc <builds@orkes.io>

# Install required build dependencies
RUN apk add --no-cache python3 make g++ curl

# Set working directory
WORKDIR /usr/src/app

# Copy only package.json and lock file for better build caching
COPY ./ui/package.json ./ui/yarn.lock ./
COPY docker/server/nginx /app/config/nginx

# Install dependencies (cached if no changes in package.json/yarn.lock)
RUN yarn install

# Copy the full source (node_modules excluded via .dockerignore)
COPY ./ui .

# Include Monaco sources in the bundle (instead of using CDN)
ENV REACT_APP_MONACO_EDITOR_USING_CDN=false
ENV REACT_APP_ENABLE_ERRORS_INSPECTOR=true

# Build the production-ready static assets
RUN cp -r node_modules/monaco-editor public/ && yarn build

# ============== UI FINAL IMAGE ==============
FROM nginx:alpine

WORKDIR /usr/share/nginx/html
RUN rm -rf ./*
COPY --from=builder /usr/src/app/build /usr/share/nginx/html

#COPY --from=builder /app/config/nginx/nginx.conf /etc/nginx/http.d/default.conf
COPY --from=builder /app/config/nginx /etc/nginx/http.d
COPY --from=builder /app/config/nginx/nginx-fe-local.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
