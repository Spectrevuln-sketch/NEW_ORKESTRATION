# Dockerfile.redis-master
FROM redis:latest

#WORKDIR .

COPY docker/server/config/redis-replica.conf /etc/redis/redis-replica.conf

EXPOSE 6379

HEALTHCHECK --interval=10s --timeout=5s --retries=5 CMD redis-cli ping || exit 1

#CMD ["redis-server", "/etc/redis/redis.conf", "--appendonly", "yes"]
CMD ["redis-server", "/etc/redis/redis-replica.conf"]
