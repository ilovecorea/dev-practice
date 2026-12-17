#!/usr/bin/env python3
"""날짜 차이와 요일을 출력한다. %a는 locale에 따라 달라진다."""
import locale
from datetime import date

locale.setlocale(locale.LC_TIME, "")  # 환경 변수(LANG, LC_ALL)의 locale을 쓴다
d1, d2 = date(2026, 12, 16), date(2027, 3, 16)
print((d2 - d1).days, d2 - d1)
print(d1.weekday(), d1.isoweekday(), "월화수목금토일"[d1.weekday()])
print(d1.strftime("%a %A"))
