#!/usr/bin/env python3
"""거래번호 순으로 정렬한 두 파일을 한 번씩만 읽어 대조한다(정렬 병합 대조).

사용: python3 merge_recon.py 기준일 정렬한_원장파일 정렬한_기관파일
종료 코드: 0 일치, 1 불일치, 2 입력 오류
"""
import csv
import resource
import sys
from collections import Counter
from decimal import Decimal
from itertools import groupby
from operator import attrgetter

from reconlib import read_ledger, read_partner

FIELDS = [("amount", "금액"), ("status", "상태"), ("account", "계좌번호")]


def prepare(records, bizdate, side, stats, emit):
    """정렬 순서를 확인하고, 같은 거래번호를 묶어 하나만 넘긴다.
    기준일이 다른 거래와 중복은 emit으로 차이 목록에 적고, 정상 거래의 건수와 합계를 stats에 센다."""
    prev = None
    current = (r for r in records if r.date == bizdate or emit(side, "기준일 다름", r.key, "거래일자", r.date))
    for key, group in groupby(current, key=attrgetter("key")):
        if prev is not None and key < prev:
            raise ValueError(f"{side} 파일이 거래번호 순으로 정렬되지 않음: {prev} 다음에 {key}")
        prev = key
        group = list(group)
        if len(group) > 1:
            emit(side, f"{side} 중복", key, "건수", len(group))
        r = group[-1]  # recon.py의 dict처럼 뒤의 레코드를 남긴다
        for g in group:
            if g.status == "정상":
                stats[0] += 1
                stats[1] += g.amount
        yield r


def main():
    if len(sys.argv) != 4:
        print(__doc__.strip(), file=sys.stderr)
        return 2
    bizdate, ledger_path, partner_path = sys.argv[1:]
    out = f"diff_{bizdate}.csv"
    kinds = Counter()
    with open(out, "w", encoding="utf-8-sig", newline="") as f:
        w = csv.writer(f)
        w.writerow(["구분", "거래번호", "항목", "원장", "기관"])

        def emit(side, kind, key, item, value):
            """차이 한 줄을 바로 파일에 쓴다. 기준일 필터에서 쓰려고 False를 돌려준다."""
            w.writerow([kind, key, item, value, ""] if side == "원장" else [kind, key, item, "", value])
            kinds[kind] += 1
            return False

        ls, ps = [0, Decimal(0)], [0, Decimal(0)]
        a_iter = prepare(read_ledger(ledger_path), bizdate, "원장", ls, emit)
        b_iter = prepare(read_partner(partner_path), bizdate, "기관", ps, emit)
        both = 0
        try:
            a, b = next(a_iter, None), next(b_iter, None)
            while a is not None or b is not None:
                if b is None or (a is not None and a.key < b.key):
                    emit("원장", "원장에만 있음", a.key, "금액", a.amount)
                    a = next(a_iter, None)
                elif a is None or b.key < a.key:
                    emit("기관", "기관에만 있음", b.key, "금액", b.amount)
                    b = next(b_iter, None)
                else:
                    both += 1
                    for field, name in FIELDS:
                        if getattr(a, field) != getattr(b, field):
                            w.writerow([f"{name} 다름", a.key, name, getattr(a, field), getattr(b, field)])
                            kinds[f"{name} 다름"] += 1
                    a, b = next(a_iter, None), next(b_iter, None)
        except (OSError, ValueError) as e:
            print(f"입력 오류: {e}", file=sys.stderr)
            return 2

    print(f"기준일 {bizdate}")
    print("구분       건수              금액")
    print(f"원장 {ls[0]:>9,} {ls[1]:>17,}")
    print(f"기관 {ps[0]:>9,} {ps[1]:>17,}")
    print(f"차이 {ls[0] - ps[0]:>9,} {ls[1] - ps[1]:>17,}")
    print(f"양쪽에 있음 {both:,}건, 원장에만 {kinds['원장에만 있음']}건, 기관에만 {kinds['기관에만 있음']}건")
    for kind, c in kinds.most_common():
        print(f"  {kind} {c}건")
    print(f"차이 목록: {out} ({sum(kinds.values())}건)")
    mem = resource.getrusage(resource.RUSAGE_SELF).ru_maxrss // 1024
    print(f"최대 메모리: {mem} MB")
    matched = not kinds and ls == ps
    print("결과:", "일치" if matched else "불일치")
    return 0 if matched else 1


if __name__ == "__main__":
    sys.exit(main())
