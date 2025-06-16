# Use official Nginx base image
FROM nginx:latest

# Set working directory
WORKDIR /etc/nginx

# Copy custom nginx config
COPY docker/server/nginx/nginx-be.conf /etc/nginx/conf.d/default.conf

# Optional: Copy static assets or index.html if needed
# COPY ./html /usr/share/nginx/html

# Expose port
EXPOSE 80

# Start nginx in foreground
CMD ["nginx", "-g", "daemon off;"]


