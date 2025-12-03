#!/bin/bash

set -e

echo "🔧 Creating directories..."
mkdir -p sentinel
mkdir -p sentinel-data/sentinel-1
mkdir -p sentinel-data/sentinel-2
mkdir -p sentinel-data/sentinel-3

echo "📄 Creating sentinel config files..."
for i in 1 2 3; do
  cat <<EOF > sentinel/sentinel-$i.conf
port 26379
sentinel monitor mymaster redis-master 6379 2
sentinel down-after-milliseconds mymaster 5000
sentinel failover-timeout mymaster 10000
sentinel parallel-syncs mymaster 1
dir /data
EOF
done

echo "🔐 Setting permissions..."
chmod 666 server/config/redis.conf
chmod 666 sentinel/sentinel-*.conf
chmod -R 777 sentinel-data

echo "✅ All done. You can now run: docker-compose up -d"
