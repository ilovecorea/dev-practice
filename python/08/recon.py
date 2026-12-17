#!/usr/bin/env python3
"""원장 파일과 기관 파일을 대조한다.

사용: python3 recon.py 기준일(YYYYMMDD) [--dir 폴더]
종료 코드: 0 일치, 1 불일치, 2 입력 오류
"""
import argparse
import csv
import resource
import sys
from collections import Counter
from decimal import Decimal
from pathlib import Path

from reconlib import read_ledger, read_partner

FIELDS = [("amount", "금액"), ("status", "상태"), ("account", "계좌번호")]


def side_row(side, kind, key, item, value):
    """차이 목록의 한 줄. 값은 원장 열이나 기관 열 가운데 한쪽에 넣는다."""
    return [kind, key, item, value, ""] if side == "원장" else [kind, key, item, "", value]


def load(records, bizdate, diffs, side):
    """레코드를 거래번호별 dict로 모으고, 정상 거래의 건수와 금액 합계를 함께 센다.
    기준일이 다른 거래는 빼고, 중복 거래는 diffs에 적는다."""
    table = {}
    counts = Counter()
    n, total = 0, Decimal(0)
    for r in records:
        if r.date != bizdate:
            diffs.append(side_row(side, "기준일 다름", r.key, "거래일자", r.date))
            continue
        counts[r.key] += 1
        table[r.key] = r  # 중복이면 뒤의 레코드가 남는다
        if r.status == "정상":
            n += 1
            total += r.amount
    for key, c in counts.items():
        if c > 1:
            diffs.append(side_row(side, f"{side} 중복", key, "건수", c))
    return table, n, total


def compare(led, par, diffs):
    """거래번호 단위 대조: 한쪽에만 있는 거래와 값이 다른 거래를 diffs에 적는다."""
    only_led = led.keys() - par.keys()
    only_par = par.keys() - led.keys()
    both = led.keys() & par.keys()
    for key in sorted(only_led):
        diffs.append(["원장에만 있음", key, "금액", led[key].amount, ""])
    for key in sorted(only_par):
        diffs.append(["기관에만 있음", key, "금액", "", par[key].amount])
    for key in sorted(both):
        a, b = led[key], par[key]
        for field, name in FIELDS:
            if getattr(a, field) != getattr(b, field):
                diffs.append([f"{name} 다름", key, name, getattr(a, field), getattr(b, field)])
    return len(both), len(only_led), len(only_par)


def main():
    p = argparse.ArgumentParser(description="원장 파일과 기관 파일을 대조한다.")
    p.add_argument("date", help="기준일(YYYYMMDD)")
    p.add_argument("--dir", default=".", help="파일이 있는 폴더(기본 현재 폴더)")
    args = p.parse_args()

    base = Path(args.dir)
    diffs = []
    try:
        led, ln, ls = load(read_ledger(base / f"ledger_{args.date}.csv"), args.date, diffs, "원장")
        par, pn, ps = load(read_partner(base / f"partner_{args.date}.txt"), args.date, diffs, "기관")
    except (OSError, ValueError) as e:
        print(f"입력 오류: {e}", file=sys.stderr)
        return 2

    # 1단계: 정상 거래의 건수와 금액 합계
    print(f"기준일 {args.date}")
    print("구분       건수              금액")
    print(f"원장 {ln:>9,} {ls:>17,}")
    print(f"기관 {pn:>9,} {ps:>17,}")
    print(f"차이 {ln - pn:>9,} {ls - ps:>17,}")

    # 2단계: 거래번호 단위 대조
    both, only_led, only_par = compare(led, par, diffs)
    print(f"양쪽에 있음 {both:,}건, 원장에만 {only_led}건, 기관에만 {only_par}건")
    for kind, c in Counter(d[0] for d in diffs).most_common():
        print(f"  {kind} {c}건")

    out = base / f"diff_{args.date}.csv"
    with open(out, "w", encoding="utf-8-sig", newline="") as f:
        w = csv.writer(f)
        w.writerow(["구분", "거래번호", "항목", "원장", "기관"])
        w.writerows(diffs)
    print(f"차이 목록: {out} ({len(diffs)}건)")

    mem = resource.getrusage(resource.RUSAGE_SELF).ru_maxrss // 1024  # 리눅스에서 ru_maxrss 단위는 KB
    print(f"최대 메모리: {mem} MB")
    matched = not diffs and (ln, ls) == (pn, ps)
    print("결과:", "일치" if matched else "불일치")
    return 0 if matched else 1


if __name__ == "__main__":
    sys.exit(main())
