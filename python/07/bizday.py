#!/usr/bin/env python3
"""휴일 목록 파일로 영업일을 계산한다.

사용 예:
  python3 bizday.py 20261224          # 다음 영업일
  python3 bizday.py 20261224 -n 3     # 3영업일 뒤
  python3 bizday.py 20261224 -n -1    # 전 영업일
"""
import argparse
import sys
from datetime import datetime, timedelta
from pathlib import Path

HOLIDAY_FILE = Path(__file__).with_name("holidays.txt")
ONE_DAY = timedelta(days=1)


def parse_ymd(text):
    if len(text) != 8 or not text.isdigit():
        raise ValueError(f"YYYYMMDD 여덟 자리가 아님: {text!r}")
    return datetime.strptime(text, "%Y%m%d").date()


def load_holidays(path):
    """휴일 파일을 읽어 date의 set으로 돌려준다. 빈 줄과 # 뒤의 설명은 건너뛴다."""
    holidays = set()
    with open(path, encoding="utf-8") as f:
        for no, line in enumerate(f, 1):
            text = line.split("#", 1)[0].strip()
            if not text:
                continue
            try:
                holidays.add(parse_ymd(text))
            except ValueError as e:
                raise ValueError(f"{path}:{no}: {e}") from None
    return holidays


def is_bizday(d, holidays):
    """토요일(5)과 일요일(6), 휴일 목록에 있는 날이 아니면 영업일이다."""
    return d.weekday() < 5 and d not in holidays


def add_bizdays(d, n, holidays):
    """d에서 n영업일 뒤의 날짜. n이 음수면 앞으로 센다. n이 0이면 d가 영업일이 아닐 때 다음 영업일."""
    if n == 0:
        while not is_bizday(d, holidays):
            d += ONE_DAY
        return d
    step = ONE_DAY if n > 0 else -ONE_DAY
    for _ in range(abs(n)):
        d += step
        while not is_bizday(d, holidays):
            d += step
    return d


def count_bizdays(start, end, holidays):
    """start부터 end까지(양쪽 포함) 영업일 수."""
    days = (end - start).days + 1
    return sum(1 for i in range(days) if is_bizday(start + timedelta(days=i), holidays))


def main():
    parser = argparse.ArgumentParser(description="휴일 목록으로 영업일을 계산한다.")
    parser.add_argument("date", help="기준일(YYYYMMDD)")
    parser.add_argument("-n", type=int, default=1, help="영업일 수(기본 1, 음수면 앞으로)")
    args = parser.parse_args()

    holidays = load_holidays(HOLIDAY_FILE)
    base = parse_ymd(args.date)
    result = add_bizdays(base, args.n, holidays)

    # 휴일 목록에 그 해의 휴일이 하나도 없으면 목록을 갱신하지 않은 것으로 본다.
    years = {h.year for h in holidays}
    for d in (base, result):
        if d.year not in years:
            print(f"휴일 목록에 {d.year}년 휴일이 없음: {HOLIDAY_FILE}", file=sys.stderr)
            return 2
    print(f"{result:%Y%m%d}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
