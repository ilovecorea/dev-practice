#!/bin/bash
# 7편: Nexus 3.99.2 를 Docker 로 실행하고, 상태 확인 주소가 응답할 때까지 기다린다.
# 저장소 데이터는 Docker 볼륨 egov-nexus-data 에 보관한다. 처음 실행할 때는 1~3분 걸린다.
# 포트는 NEXUS_PORT 로 바꿀 수 있다(기본 18091).
set -euo pipefail
PORT="${NEXUS_PORT:-18091}"
docker run -d --name egov-nexus -p "$PORT:8081" \
  -v egov-nexus-data:/nexus-data sonatype/nexus3:3.99.2
until curl -s -o /dev/null -w "%{http_code}" \
  "http://localhost:$PORT/service/rest/v1/status/writable" | grep -q 200; do sleep 5; done
echo "Nexus 가 응답한다: http://localhost:$PORT"
