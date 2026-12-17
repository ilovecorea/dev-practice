import sys

# 레코드마다 바이트 수, 문자 수, 내용을 보여 준다
with open(sys.argv[1], "rb") as f:
    for no, raw in enumerate(f, 1):
        raw = raw.rstrip(b"\n")
        text = raw.decode("euc-kr")
        print(f"{no} bytes={len(raw)} chars={len(text)} [{text}]")
