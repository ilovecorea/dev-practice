#!/bin/bash
# 0.2초마다 HTTPS 요청을 보내고 응답 코드별 횟수를 센다. 사용법: ./loop.sh <횟수>
docker exec cli sh -c 'for i in $(seq 1 '"$1"'); do
  curl -s -o /dev/null -w "%{http_code}\n" --cacert /root.crt https://www.lab.internal/; sleep 0.2; done | sort | uniq -c'
