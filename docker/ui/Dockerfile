# --------------------------------------------------------------------------------------------------
# Stage 1: Build UI using Node.js in Alpine
# --------------------------------------------------------------------------------------------------
FROM node:20-alpine AS builder
LABEL maintainer="Orkes OSS <oss@orkes.io>"

# Install required build dependencies
RUN apk add --no-cache python3 make g++ curl

# Set working directory
WORKDIR /usr/src/app

# Copy only package.json and lock file for better build caching
COPY ./ui/package.json ./ui/yarn.lock ./
COPY docker/server/nginx /app/nginx
# Install dependencies (cached if no changes in package.json/yarn.lock)
RUN yarn install

# Copy the full source (node_modules excluded via .dockerignore)
COPY ./ui .

# Include Monaco sources in the bundle (instead of using CDN)
ENV REACT_APP_MONACO_EDITOR_USING_CDN=false
ENV REACT_APP_ENABLE_ERRORS_INSPECTOR=true

# Build the production-ready static assets
RUN cp -r node_modules/monaco-editor public/ && yarn build

# --------------------------------------------------------------------------------------------------
# Stage 2: Serve with NGINX (small, efficient runtime image)
# --------------------------------------------------------------------------------------------------
FROM nginx:alpine
LABEL maintainer="Orkes OSS <oss@orkes.io>"

# Remove default NGINX static content
RUN rm -rf /usr/share/nginx/html/*

# Copy built UI from the previous stage
COPY --from=builder /usr/src/app/build /usr/share/nginx/html

# Make app folders
RUN mkdir -p /etc/nginx/http.d/
COPY --from=builder /app/nginx/ /etc/nginx/http.d/

# Optional: add custom NGINX config for React SPA (to handle client-side routing)
#COPY ./ui/nginx.conf /etc/nginx/conf.d/default.conf

# Expose port and run
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
