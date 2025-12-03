# Dockerfile.redis-sentinel
FROM redis:latest

#RUN apk add curl

WORKDIR /app

RUN mkdir -p /app/config

COPY docker/server/config/sentinel.conf /app/config/sentinel.conf
#COPY docker/server/config/config-redis-sentinel.properties /app/config/config-redis-sentinel.properties

RUN chmod 644 /app/config/sentinel.conf

COPY docker/server/bin/sentinel-entrypoint.sh /app/sentinel-entrypoint.sh
RUN chmod +x /app/sentinel-entrypoint.sh

EXPOSE 26379

HEALTHCHECK --interval=10s --timeout=5s --retries=5 CMD redis-cli ping || exit 1

ENTRYPOINT ["/app/sentinel-entrypoint.sh"]
#CMD ["redis-sentinel", "/etc/redis/sentinel.conf"]
#CMD ["redis-sentinel", "/data/sentinel.conf", "--appendonly", "yes"]
