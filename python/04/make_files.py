#!/usr/bin/env python3
"""4편 실습 파일을 만든다: 인코딩과 줄 끝이 다른 지점 파일, 날짜별 로그 파일."""
import datetime
import os
from pathlib import Path

BRANCHES = "code,name\n0101,강남지점\n0102,잠실지점\n0103,홍대지점\n"

inbox = Path("inbox")
inbox.mkdir(exist_ok=True)
(inbox / "branch-utf8.csv").write_text(BRANCHES, encoding="utf-8")
(inbox / "branch-euckr.csv").write_text(BRANCHES, encoding="euc-kr")
(inbox / "branch-bom.csv").write_text(BRANCHES, encoding="utf-8-sig")
(inbox / "branch-crlf.csv").write_bytes(BRANCHES.replace("\n", "\r\n").encode("utf-8"))
(inbox / "customer-cp949.csv").write_text("cust_id,name\nC001,김철수\nC002,이똠순\n", encoding="cp949")
# EUC-KR 파일 뒤에 UTF-8 줄이 섞여 들어간 파일
broken = BRANCHES.encode("euc-kr") + "0104,신촌지점\n".encode("utf-8") + "0105,목동지점\n".encode("euc-kr")
(inbox / "branch-broken.csv").write_bytes(broken)

# 12월 1일부터 16일까지 날짜별 로그. 수정 시각을 그 날짜 23시 50분으로 맞춘다
logs = Path("logs")
logs.mkdir(exist_ok=True)
for day in range(1, 17):
    d = datetime.datetime(2026, 12, day, 23, 50)
    p = logs / f"app-{d:%Y%m%d}.log"
    p.write_text("".join(f"{d:%Y-%m-%d} 23:50:{i % 60:02d} INFO 배치 처리 {i}건\n" for i in range(2000)),
                 encoding="utf-8")
    os.utime(p, (d.timestamp(), d.timestamp()))
print("만든 파일:", len(list(inbox.iterdir())) + len(list(logs.iterdir())))
