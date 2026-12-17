#!/usr/bin/env python3
"""CSV를 읽어 기관 파일 형식(EUC-KR, 레코드 50바이트)의 고정 길이 파일을 쓴다."""
import csv
import os
import sys

from layout import ENCODING, LAYOUT, RECORD_LEN


def text_field(value, size):
    """문자 필드: 바이트 기준으로 자르고, 뒤를 공백으로 채운다."""
    raw = value.encode(ENCODING)
    if len(raw) > size:
        # 한 글자를 반으로 자르지 않도록, 디코딩되는 길이까지 줄인다
        raw = raw[:size].decode(ENCODING, errors="ignore").encode(ENCODING)
        print(f"경고: {size}바이트를 넘어 잘랐습니다: {value!r}", file=sys.stderr)
    return raw + b" " * (size - len(raw))


def number_field(value, size):
    """숫자 필드: 0 이상의 정수를 앞을 0으로 채워 쓴다. 넘치면 오류를 낸다."""
    digits = str(value)
    if len(digits) > size or not digits.isdigit():
        raise ValueError(f"{size}자리 숫자 필드에 들어가지 않습니다: {value}")
    return digits.zfill(size).encode("ascii")


def build(kind, values):
    """LAYOUT의 필드 순서와 길이대로 레코드를 만든다. 정수는 숫자 필드로 쓴다."""
    raw = b""
    for name, start, length in LAYOUT[kind]:
        assert len(raw) == start - 1, (kind, name, len(raw))
        value = values[name]
        if isinstance(value, int):
            raw += number_field(value, length)
        else:
            raw += text_field(value, length)
    raw += b" " * (RECORD_LEN - len(raw))
    assert len(raw) == RECORD_LEN, len(raw)
    return raw + b"\n"


def sign(value):
    return "-" if value < 0 else "+"


def main(src, dst, base_date):
    count, total = 0, 0
    tmp = dst + ".tmp"
    with open(src, encoding="utf-8", newline="") as f, open(tmp, "wb") as out:
        out.write(build("H", {"kind": "H", "base_date": base_date, "org": "K01"}))
        for row in csv.DictReader(f):
            amount = int(row["amount"])
            out.write(build("D", {"kind": "D", "tx_id": row["tx_id"],
                                  "account": row["account"], "name": row["name"],
                                  "sign": sign(amount), "amount": abs(amount),
                                  "status": "00"}))
            count += 1
            total += amount
        out.write(build("T", {"kind": "T", "count": count,
                              "sign": sign(total), "total": abs(total)}))
    os.replace(tmp, dst)
    print(f"{dst}: {count}건, 합계 {total:,}원")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2], sys.argv[3])
