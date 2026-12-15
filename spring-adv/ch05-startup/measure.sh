#!/bin/bash
# 시작 시간을 7번 측정한다.
# 사용: ./measure.sh <디렉터리> <java 인자...>
# 예: ./measure.sh application -XX:AOTCache=app.aot -jar demo-0.0.1-SNAPSHOT.jar
D=$1; shift
for i in 1 2 3 4 5 6 7; do
  (cd $D && java "$@" > /tmp/start-$i.log 2>&1 &)
  until grep -q "Started" /tmp/start-$i.log; do sleep 0.1; done
  grep -o "process running for [0-9.]*" /tmp/start-$i.log
  kill $(lsof -nP -iTCP:8083 -sTCP:LISTEN -t)
  while lsof -nP -iTCP:8083 -sTCP:LISTEN > /dev/null; do sleep 0.2; done
done
