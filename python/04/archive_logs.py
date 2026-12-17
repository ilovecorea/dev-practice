#!/usr/bin/env python3
"""보관 기간이 지난 로그를 gzip으로 압축해 월별 보관 폴더로 옮긴다."""
import argparse
import datetime
import gzip
import os
import shutil
import sys
import tempfile
from pathlib import Path


def parse_args():
    p = argparse.ArgumentParser(description="오래된 로그를 압축해 보관한다.")
    p.add_argument("log_dir", type=Path, help="로그 폴더")
    p.add_argument("archive_dir", type=Path, help="보관 폴더")
    p.add_argument("--days", type=int, default=7, help="남겨 둘 일수 (기본값: 7)")
    p.add_argument("--base-date", default=datetime.date.today().strftime("%Y%m%d"),
                   help="기준일 YYYYMMDD (기본값: 오늘)")
    p.add_argument("--dry-run", action="store_true", help="대상만 출력하고 바꾸지 않는다")
    return p.parse_args()


def gzip_atomic(src, dst):
    """src를 압축해 dst에 쓴다. 중간에 실패하면 dst를 만들지 않는다."""
    fd, tmp = tempfile.mkstemp(dir=dst.parent, prefix=f".{dst.name}.", suffix=".tmp")
    try:
        with open(src, "rb") as fin, open(fd, "wb") as raw, gzip.GzipFile(fileobj=raw, mode="wb") as fout:
            shutil.copyfileobj(fin, fout)
        shutil.copymode(src, tmp)  # mkstemp는 권한 600으로 만들므로 원본 권한을 복사한다
        os.replace(tmp, dst)
    except BaseException:
        os.unlink(tmp)
        raise


def main():
    args = parse_args()
    base = datetime.datetime.strptime(args.base_date, "%Y%m%d")
    cutoff = (base - datetime.timedelta(days=args.days)).timestamp()
    targets = sorted(p for p in args.log_dir.glob("*.log") if p.stat().st_mtime < cutoff)
    print(f"기준 시각 {datetime.datetime.fromtimestamp(cutoff):%Y-%m-%d %H:%M} 이전 파일 {len(targets)}개")

    for src in targets:
        mtime = datetime.datetime.fromtimestamp(src.stat().st_mtime)
        dst_dir = args.archive_dir / f"{mtime:%Y%m}"
        dst = dst_dir / (src.name + ".gz")
        if args.dry_run:
            print("대상", src, "->", dst)
            continue
        dst_dir.mkdir(parents=True, exist_ok=True)
        gzip_atomic(src, dst)
        # 압축 파일을 다시 풀어 원본과 크기가 같은지 확인한 뒤 원본을 지운다
        with gzip.open(dst, "rb") as f:
            restored = sum(len(chunk) for chunk in iter(lambda: f.read(1024 * 1024), b""))
        if restored != src.stat().st_size:
            print(f"크기가 다릅니다: {src} {src.stat().st_size} {restored}", file=sys.stderr)
            return 1
        os.utime(dst, (src.stat().st_atime, src.stat().st_mtime))  # 수정 시각을 원본과 같게
        src.unlink()
        print("보관", src, "->", dst)
    return 0


if __name__ == "__main__":
    sys.exit(main())
