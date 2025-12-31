# ===========================================================================================================
# 1. Build React UI
# ===========================================================================================================
FROM alpine:3.20 AS ui-builder

RUN apk add --no-cache nodejs npm yarn

WORKDIR /conductor/ui
COPY ../../ui .

ENV REACT_APP_MONACO_EDITOR_USING_CDN=false
ENV REACT_APP_ENABLE_ERRORS_INSPECTOR=true

# RUN npm ci --legacy-peer-deps
RUN npm install --legacy-peer-deps
RUN cp -r node_modules/monaco-editor public/
RUN npm run build

# ===========================================================================================================
# 2. Runtime (Nginx)
# ===========================================================================================================
FROM nginx:1.27-alpine

# Copy hasil build UI
COPY --from=ui-builder /conductor/ui/build /usr/share/nginx/html

# Copy nginx config custom
COPY ../../docker/server/nginx/nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
