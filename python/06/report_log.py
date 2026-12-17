#!/usr/bin/env python3
"""거래 로그(.log, .gz)를 읽어 거래별 건수, 실패, 응답 시간과 예외 종류를 집계한다."""
import argparse
import csv
import gzip
import statistics
import sys
from collections import Counter, defaultdict
from datetime import datetime

from logpat import LINE
from pct import percentile

TS_FMT = "%Y-%m-%d %H:%M:%S"


def ts_arg(text):
    """--since, --until 인자를 datetime으로 바꾼다. 형식이 틀리면 argparse가 오류를 낸다."""
    try:
        return datetime.strptime(text, TS_FMT)
    except ValueError:
        raise argparse.ArgumentTypeError(f"시각 형식은 YYYY-MM-DD HH:MM:SS: {text!r}")


def open_log(path):
    if path.endswith(".gz"):
        return gzip.open(path, "rt", encoding="utf-8")
    return open(path, encoding="utf-8")


def records(paths, skipped):
    """거래 줄 하나와 그 뒤에 이어지는 스택 줄을 묶어 (match, 스택 줄 목록)으로 돌려준다."""
    for path in paths:
        current = None
        with open_log(path) as f:
            for line in f:
                line = line.rstrip("\n")
                m = LINE.fullmatch(line)
                if m:
                    if current:
                        yield current
                    current = (m, [])
                elif current and (line.startswith("\tat ") or line.startswith("java.")):
                    current[1].append(line)
                else:
                    skipped.append((path, line))
        if current:
            yield current


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("logs", nargs="+", help="로그 파일(.gz 가능)")
    p.add_argument("--since", type=ts_arg, help="이 시각부터(포함)")
    p.add_argument("--until", type=ts_arg, help="이 시각 전까지(제외)")
    p.add_argument("--csv", help="결과를 저장할 CSV 파일")
    args = p.parse_args()

    elapsed, fails, errors = defaultdict(list), Counter(), Counter()
    skipped = []
    for m, stack in records(args.logs, skipped):
        t = datetime.strptime(m["ts"][:19], TS_FMT)
        if (args.since and t < args.since) or (args.until and t >= args.until):
            continue
        elapsed[m["tx"]].append(int(m["ms"]))
        if m["result"] == "FAIL":
            fails[m["tx"]] += 1
            exc = stack[0].split(":")[0] if stack else "-"
            errors[(m["code"], exc)] += 1

    rows = []
    for tx in sorted(elapsed):
        v = elapsed[tx]
        rows.append({"tx": tx, "count": len(v), "fail": fails[tx],
                     "mean": round(statistics.mean(v), 1),
                     "p95": percentile(v, 95), "max": max(v)})

    print(f"{'tx':<6}{'count':>7}{'fail':>6}{'mean':>8}{'p95':>6}{'max':>6}")
    for r in rows:
        print(f"{r['tx']:<6}{r['count']:>7,}{r['fail']:>6}{r['mean']:>8}"
              f"{r['p95']:>6}{r['max']:>6}")
    print("오류 코드와 예외:")
    for (code, exc), n in errors.most_common():
        print(f"  {code} {exc} {n}건")
    print(f"건너뛴 줄 {len(skipped)}개", file=sys.stderr)

    if args.csv:
        with open(args.csv, "w", encoding="utf-8", newline="") as f:
            w = csv.DictWriter(f, fieldnames=list(rows[0]))
            w.writeheader()
            w.writerows(rows)


if __name__ == "__main__":
    main()
