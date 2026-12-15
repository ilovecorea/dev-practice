#!/bin/bash
# 같은 쿠키로 <횟수>만큼 1초마다 요청을 보낸다. 사용법: ./session.sh <횟수>
docker exec ha-cli sh -c 'rm -f /tmp/c.txt; for i in $(seq 1 '"$1"'); do
  curl -s -m 3 -b /tmp/c.txt -c /tmp/c.txt http://10.90.0.11/session.jsp || echo "$(TZ=KST-9 date +%T) 실패"; sleep 1; done'
