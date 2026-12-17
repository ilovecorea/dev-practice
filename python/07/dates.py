#!/usr/bin/env python3
"""기준일(YYYYMMDD)에서 배치에 자주 쓰는 날짜를 계산한다."""
import calendar
import sys
from datetime import date, datetime, timedelta

WEEKDAYS = "월화수목금토일"  # date.weekday()는 월요일이 0, 일요일이 6


def parse_ymd(text):
    """YYYYMMDD 여덟 자리만 받는다. strptime은 '2026121'도 받아들이므로 길이를 먼저 확인한다."""
    if len(text) != 8 or not text.isdigit():
        raise ValueError(f"YYYYMMDD 여덟 자리가 아님: {text!r}")
    return datetime.strptime(text, "%Y%m%d").date()


def month_end(d):
    """d가 속한 달의 말일."""
    return d.replace(day=calendar.monthrange(d.year, d.month)[1])


def add_months(d, n):
    """n개월 뒤(음수면 앞)의 같은 날. 그 달에 같은 날이 없으면 말일로 맞춘다."""
    index = d.year * 12 + (d.month - 1) + n
    year, month = divmod(index, 12)
    last = calendar.monthrange(year, month + 1)[1]
    return date(year, month + 1, min(d.day, last))


def main():
    base = parse_ymd(sys.argv[1]) if len(sys.argv) > 1 else date.today()
    first = base.replace(day=1)
    rows = [
        ("기준일", base),
        ("어제", base - timedelta(days=1)),
        ("월초", first),
        ("월말", month_end(base)),
        ("전월 말일", first - timedelta(days=1)),
        ("전월 같은 날", add_months(base, -1)),
        ("1개월 뒤", add_months(base, 1)),
    ]
    for name, d in rows:
        print(f"{name}\t{d:%Y%m%d} ({WEEKDAYS[d.weekday()]})")


if __name__ == "__main__":
    main()
