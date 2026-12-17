#!/usr/bin/env python3
"""파일을 읽는 방법에 따라 최대 메모리 사용량이 어떻게 다른지 본다.
사용법: count_lines.py {iter|readlines|read} 파일"""
import gzip
import resource
import sys


def open_text(path):
    """이름이 .gz로 끝나면 압축을 풀면서 읽는다."""
    if path.endswith(".gz"):
        return gzip.open(path, "rt", encoding="utf-8")
    return open(path, encoding="utf-8")


mode, path = sys.argv[1], sys.argv[2]
count = 0
total = 0
with open_text(path) as f:
    next(f)  # 헤더
    if mode == "iter":
        lines = f  # 파일 객체를 그대로 돌면 한 줄씩 읽는다
    elif mode == "readlines":
        lines = f.readlines()  # 모든 줄을 리스트로 읽는다
    else:
        lines = f.read().splitlines()  # 파일 전체를 문자열 하나로 읽은 뒤 나눈다
    for line in lines:
        count += 1
        total += int(line.split(",")[2])

peak_kb = resource.getrusage(resource.RUSAGE_SELF).ru_maxrss  # 리눅스에서는 KB 단위
print(f"{mode:9} {count:,}건 합계 {total:,}원 최대 메모리 {peak_kb / 1024:.1f} MB")
