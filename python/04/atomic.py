#!/usr/bin/env python3
"""파일을 그대로 덮어쓰는 방법과 임시 파일에 쓴 뒤 바꾸는 방법을 비교한다."""
import os
import tempfile
from pathlib import Path


def write_direct(path, lines, fail_at=None):
    with open(path, "w", encoding="utf-8") as f:
        for i, line in enumerate(lines):
            if i == fail_at:
                raise RuntimeError(f"{i}번째 줄을 쓰다 실패했습니다")
            f.write(line)


def write_atomic(path, lines, fail_at=None):
    path = Path(path)
    # 임시 파일은 결과 파일과 같은 폴더에 만든다(os.replace는 같은 파일 시스템 안에서만 동작)
    fd, tmp = tempfile.mkstemp(dir=path.parent, prefix=f".{path.name}.", suffix=".tmp")
    try:
        with open(fd, "w", encoding="utf-8") as f:
            for i, line in enumerate(lines):
                if i == fail_at:
                    raise RuntimeError(f"{i}번째 줄을 쓰다 실패했습니다")
                f.write(line)
            f.flush()
            os.fsync(f.fileno())  # 디스크에 기록한 뒤 이름을 바꾼다
        os.replace(tmp, path)
    except BaseException:
        os.unlink(tmp)
        raise


if __name__ == "__main__":
    new_lines = ["0101,3,53000\n", "0102,2,1450000\n", "0103,2,50000\n"]
    for func in (write_direct, write_atomic):
        target = Path("out/summary.csv")
        target.write_text("0101,1,10\n0102,1,20\n0103,1,30\n", encoding="utf-8")
        try:
            func(target, new_lines, fail_at=2)
        except RuntimeError as e:
            print(f"{func.__name__}: {e}")
        print(target.read_text(encoding="utf-8"), end="")
        print("남은 임시 파일:", [p.name for p in target.parent.glob(".*.tmp")])
    write_atomic(target, new_lines)
    print("성공한 뒤:", target.read_text(encoding="utf-8").splitlines())
