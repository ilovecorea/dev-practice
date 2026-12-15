#!/bin/bash
# 0.5초마다 요청을 보내고 시각, 응답 코드, 걸린 시간, 응답한 서버를 출력한다. 사용법: ./loop.sh <횟수>
docker exec cli bash -c 'for i in $(seq 1 '"$1"'); do
  r=$(curl -s -m 10 -o /tmp/b -w "%{http_code} %{time_total}" http://10.60.0.10/)
  t=$EPOCHREALTIME; echo "$(date -d @${t%.*} +%T).${t#*.} $r $(grep -o "server=[a-z0-9]*" /tmp/b || echo -)"
  sleep 0.5; done' | cut -c1-12,16-
