#!/bin/bash
# 종료된 WAS 프로세스를 다시 띄운다
for w in was1 was2; do
  docker exec $w pgrep -f app.py >/dev/null || { docker exec -d $w python3 /app.py; echo "$w 시작"; }
done
