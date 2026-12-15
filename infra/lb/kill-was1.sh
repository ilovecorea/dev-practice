#!/bin/bash
# 2초 뒤 was1의 WAS 프로세스를 종료하고 그 시각을 출력한다
sleep 2; docker exec was1 pkill -f app.py
docker exec cli bash -c 't=$EPOCHREALTIME; echo "$(date -d @${t%.*} +%T).${t#*.} was1 프로세스 종료"' | cut -c1-12,16-
