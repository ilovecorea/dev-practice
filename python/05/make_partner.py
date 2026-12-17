#!/usr/bin/env python3
"""실습용 고정 길이 파일(EUC-KR, 레코드 50바이트)을 만든다."""
ENC = "euc-kr"


def fit(text, size):
    """문자 필드: 바이트 기준으로 왼쪽 정렬하고 뒤를 공백으로 채운다."""
    raw = text.encode(ENC)
    return raw + b" " * (size - len(raw))


def num(value, size):
    """숫자 필드: 앞을 0으로 채운다."""
    return str(value).zfill(size).encode(ENC)


def signed(value, size):
    """부호 1바이트(+/-)와 숫자 필드."""
    sign = b"-" if value < 0 else b"+"
    return sign + num(abs(value), size)


rows = [
    ("T000000001", "110120000001", "김민수", 15000, "00"),
    ("T000000002", "110120000002", "이서연", 250000, "00"),
    ("T000000003", "110120000003", "최도윤", -8000, "00"),
    ("T000000004", "110120000004", "남궁하늘", 1200000, "00"),
    ("T000000006", "110120000006", "정우", 77000, "99"),
]


def data_record(tx_id, account, name, amount, status):
    return (b"D" + fit(tx_id, 10) + fit(account, 12) + fit(name, 10)
            + signed(amount, 13) + fit(status, 2) + b" ")


def build(rows, total, count):
    lines = [b"H" + num(20261216, 8) + fit("K01", 3) + b" " * 38]
    lines += [data_record(*r) for r in rows]
    lines.append(b"T" + num(count, 7) + signed(total, 15) + b" " * 26)
    return b"\n".join(lines) + b"\n"


total = sum(r[3] for r in rows)
with open("partner_20261216.dat", "wb") as f:
    f.write(build(rows, total, len(rows)))

# 검증 실습용: 이름 필드가 1바이트 짧은 레코드와, 맞지 않는 트레일러를 넣는다
bad = build(rows, total + 1000, len(rows) + 1)
bad = bad.replace(fit("정우", 10), fit("정우", 9))
with open("partner_bad.dat", "wb") as f:
    f.write(bad)
