#!/bin/bash
# 사용: ./measure.sh 실행할-명령 [인자...]
# 7번 실행해 시작 시간(process running for)과 RSS(KB)를 출력한다
mkdir -p logs
for i in 1 2 3 4 5 6 7; do
  "$@" > logs/run-$i.log 2>&1 &
  until grep -q "Started" logs/run-$i.log; do sleep 0.05; done
  PID=$(lsof -nP -iTCP:8083 -sTCP:LISTEN -t)
  echo "$(grep -o 'process running for [0-9.]*' logs/run-$i.log | awk '{print $4}') $(ps -o rss= -p $PID)"
  kill $PID
  while lsof -nP -iTCP:8083 -sTCP:LISTEN > /dev/null; do sleep 0.2; done
done
