#!/usr/bin/env python3
"""같은 epoch 시각을 서버 시간대와 Asia/Seoul로 바꿔 날짜를 비교한다."""
import os
import time
from datetime import datetime, timezone
from zoneinfo import ZoneInfo

SEOUL = ZoneInfo("Asia/Seoul")
ts = 1797438600  # 2026-12-17 01:30 (서울)

print("TZ 환경 변수 :", os.environ.get("TZ"), time.tzname)
print("서버 시간대  :", datetime.fromtimestamp(ts))
print("UTC          :", datetime.fromtimestamp(ts, timezone.utc))
print("Asia/Seoul   :", datetime.fromtimestamp(ts, SEOUL))
print("기준일(서버) :", datetime.fromtimestamp(ts).strftime("%Y%m%d"))
print("기준일(서울) :", datetime.fromtimestamp(ts, SEOUL).strftime("%Y%m%d"))
