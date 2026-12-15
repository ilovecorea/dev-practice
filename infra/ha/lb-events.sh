#!/bin/bash
# 최근 <초> 동안 HAProxy가 기록한 서버 상태 변화를 한국 시각으로 출력한다. 사용법: ./lb-events.sh <초>
docker logs -t --since "${1}s" ha-lb 2>&1 | grep -E "Z (Backup )?Server " |
  python3 -c '
import sys, datetime
for line in sys.stdin:
    t, msg = line.split(" ", 1)
    kst = datetime.datetime.fromisoformat(t[:19]) + datetime.timedelta(hours=9)
    print(kst.strftime("%H:%M:%S"), msg.split(", check duration")[0])'
