#!/usr/bin/env python3
"""큰 거래 파일을 만든다. 사용법: make_big.py 줄수 파일이름"""
import random
import sys

lines = int(sys.argv[1])
random.seed(20261216)
with open(sys.argv[2], "w", encoding="utf-8") as f:
    f.write("tx_id,branch,amount,memo\n")
    for i in range(1, lines + 1):
        f.write(f"T{i:010d},{random.choice(['0101', '0102', '0103'])},"
                f"{random.randint(1, 5000) * 100},정상 거래 메모 {i % 97:02d}\n")
