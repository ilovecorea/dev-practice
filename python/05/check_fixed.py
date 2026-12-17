#!/usr/bin/env python3
"""고정 길이 파일의 레코드 길이, 순서, 트레일러 건수와 합계를 검증한다."""
import sys

from layout import LAYOUT, RECORD_LEN, cut, signed_int


def check(path):
    errors = []
    kinds = []
    count, total, trailer = 0, 0, None
    with open(path, "rb") as f:
        for no, raw in enumerate(f, 1):
            raw = raw.rstrip(b"\n")
            if len(raw) != RECORD_LEN:
                errors.append(f"{no}행: 길이 {len(raw)}바이트(기대 {RECORD_LEN})")
                continue
            kind = raw[:1].decode("ascii", errors="replace")
            if kind not in LAYOUT:
                errors.append(f"{no}행: 알 수 없는 구분 코드 {kind!r}")
                continue
            kinds.append(kind)
            try:
                rec = cut(raw, LAYOUT[kind])
                if kind == "D":
                    count += 1
                    total += signed_int(rec["sign"], rec["amount"])
                elif kind == "T":
                    trailer = (int(rec["count"]),
                               signed_int(rec["sign"], rec["total"]))
            except (UnicodeDecodeError, ValueError) as e:
                errors.append(f"{no}행: {e}")

    if not kinds or kinds[0] != "H" or kinds[-1] != "T" or kinds.count("H") != 1 \
            or kinds.count("T") != 1:
        errors.append(f"레코드 순서 오류: 처음 {kinds[:1]}, 끝 {kinds[-1:]}")
    if trailer is not None and trailer != (count, total):
        errors.append(f"트레일러 불일치: 트레일러 {trailer[0]}건 {trailer[1]:,}원, "
                      f"데이터 {count}건 {total:,}원")
    print(f"{path}: 데이터 {count}건, 합계 {total:,}원")
    for e in errors:
        print("  오류", e)
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(check(sys.argv[1]))
