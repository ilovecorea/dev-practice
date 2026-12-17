"""기관 파일의 레코드 배치: (필드 이름, 시작 바이트(1부터), 길이)"""
ENCODING = "euc-kr"
RECORD_LEN = 50

LAYOUT = {
    "H": [("kind", 1, 1), ("base_date", 2, 8), ("org", 10, 3)],
    "D": [("kind", 1, 1), ("tx_id", 2, 10), ("account", 12, 12),
          ("name", 24, 10), ("sign", 34, 1), ("amount", 35, 13),
          ("status", 48, 2)],
    "T": [("kind", 1, 1), ("count", 2, 7), ("sign", 9, 1),
          ("total", 10, 15)],
}


def cut(raw, fields):
    """bytes 레코드를 바이트 위치로 자른 뒤 필드마다 디코딩한다."""
    rec = {}
    for name, start, length in fields:
        piece = raw[start - 1:start - 1 + length]
        rec[name] = piece.decode(ENCODING).rstrip(" ")
    return rec


def signed_int(sign, digits):
    """부호 필드와 0을 채운 숫자 필드를 정수로 바꾼다."""
    if sign not in ("+", "-") or not digits.isdigit():
        raise ValueError(f"숫자 형식 오류: sign={sign!r} digits={digits!r}")
    value = int(digits)
    return -value if sign == "-" else value
