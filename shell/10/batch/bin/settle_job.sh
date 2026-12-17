#!/bin/bash
# 정산 배치 본체 흉내: 5초마다 처리 기록을 남긴다
while true; do
  echo "$(date '+%F %T') 처리 중" >> "$1"
  sleep 5
done
