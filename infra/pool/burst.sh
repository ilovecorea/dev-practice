#!/bin/bash
# 요청 N개를 동시에 보내고, 응답 코드와 응답 시간(초, 반올림)별 건수를 센다. 사용법: ./burst.sh <N> <경로와 파라미터>
docker exec pool-cli sh -c 'for i in $(seq 1 '"$1"'); do
  curl -s -o /dev/null --max-time 30 -w "%{http_code} %{time_total}\n" "http://10.80.0.31:8080/'"$2"'" &
done; wait' | awk '{printf "%s %d초\n", $1, $2+0.5}' | sort | uniq -c
