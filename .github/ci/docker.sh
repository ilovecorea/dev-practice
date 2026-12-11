#!/bin/bash
# docker 폴더: 편별 Dockerfile 을 모두 빌드하고, 7편의 Compose 구성을 실행해 응답을 확인한다.
set -euo pipefail

for ch in ch03 ch04 ch05; do
  for f in "$ch"/hello-java/Dockerfile*; do
    docker build -q -f "$f" -t "ci-hello:$ch-$(basename "$f")" "$ch/hello-java"
  done
done
docker build -q -f ch04/layer-test/Dockerfile.later -t ci-layer:later ch04/layer-test
docker build -q -f ch04/layer-test/Dockerfile.same -t ci-layer:same ch04/layer-test

cd ch07
docker compose config --quiet
docker compose up -d --build
ok=0
for i in $(seq 1 20); do
  if curl -fs -m 2 localhost:8090 | grep -Eq '^(hello|hi) from .+ \([0-9]+\)$'; then ok=1; break; fi
  sleep 1
done
curl -s localhost:8090 || true
docker compose down -v
[ "$ok" = 1 ] || { echo "프록시 응답을 받지 못했습니다." >&2; exit 1; }
