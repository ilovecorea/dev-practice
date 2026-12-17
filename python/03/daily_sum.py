#!/usr/bin/env python3
"""일별 거래 파일을 읽어 지점별 건수와 금액 합계 파일을 만든다."""
import argparse
import datetime
import fcntl
import logging
import os
import subprocess
import sys

log = logging.getLogger("daily_sum")

EXIT_OK = 0
EXIT_ERROR = 1
EXIT_LOCKED = 3


def parse_date(text):
    """YYYYMMDD 문자열을 date로 바꾼다. 틀리면 argparse가 사용법 오류로 처리한다."""
    try:
        return datetime.datetime.strptime(text, "%Y%m%d").date()
    except ValueError:
        raise argparse.ArgumentTypeError(f"YYYYMMDD 형식의 날짜가 아닙니다: {text}")


def parse_args(argv=None):
    yesterday = datetime.date.today() - datetime.timedelta(days=1)
    parser = argparse.ArgumentParser(description="일별 거래 파일의 지점별 합계를 만든다.")
    parser.add_argument("data_dir", help="거래 파일이 있는 폴더")
    parser.add_argument("--date", type=parse_date, default=yesterday, metavar="YYYYMMDD",
                        help="기준일 YYYYMMDD (기본값: 어제)")
    parser.add_argument("--mode", choices=["sum", "check"], default="sum",
                        help="sum: 합계 파일 만들기, check: 형식만 검사 (기본값: sum)")
    parser.add_argument("--out", required=True, help="결과 파일을 만들 폴더")
    parser.add_argument("-v", "--verbose", action="store_true", help="DEBUG 로그도 남긴다")
    return parser.parse_args(argv)


def setup_logging(log_dir, verbose):
    os.makedirs(log_dir, exist_ok=True)
    logging.basicConfig(
        level=logging.DEBUG if verbose else logging.INFO,
        format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
        datefmt="%Y-%m-%d %H:%M:%S",
        handlers=[
            logging.StreamHandler(),  # 화면(표준 오류)
            logging.FileHandler(os.path.join(log_dir, "daily_sum.log"), encoding="utf-8"),
        ],
    )


def summarize(path):
    """거래 파일을 읽어 {지점: [건수, 금액]}을 돌려준다."""
    totals = {}
    with open(path, encoding="utf-8") as f:
        next(f)  # 첫 줄은 헤더
        for lineno, line in enumerate(f, start=2):
            tx_id, branch, amount = line.rstrip("\n").split(",")
            if int(amount) <= 0:
                log.warning("%d행 금액이 0 이하입니다: %s", lineno, amount)
            entry = totals.setdefault(branch, [0, 0])
            entry[0] += 1
            entry[1] += int(amount)
            log.debug("%d행 %s %s %s", lineno, tx_id, branch, amount)
    return totals


def run(args):
    biz_date = args.date.strftime("%Y%m%d")
    log.info("시작 기준일=%s 모드=%s", biz_date, args.mode)

    src = os.path.join(args.data_dir, f"trades-{biz_date}.csv")
    if not os.path.exists(src):
        log.error("거래 파일이 없습니다: %s", src)
        return EXIT_ERROR

    totals = summarize(src)
    if args.mode == "check":
        log.info("형식 검사 통과 (%d개 지점)", len(totals))
        return EXIT_OK

    out_file = os.path.join(args.out, f"branch-sum-{biz_date}.csv")
    with open(out_file, "w", encoding="utf-8") as f:
        for branch in sorted(totals):
            count, amount = totals[branch]
            f.write(f"{branch},{count},{amount}\n")
    log.info("결과 파일 %s (%d개 지점)", out_file, len(totals))

    # 원본 파일을 gzip으로 압축해 남긴다(-k: 원본 유지, -f: 이미 있으면 덮어쓰기)
    result = subprocess.run(["gzip", "-k", "-f", src], capture_output=True, text=True)
    if result.returncode != 0:
        log.error("gzip 실패 (종료 코드 %d): %s", result.returncode, result.stderr.strip())
        return EXIT_ERROR
    log.info("압축 완료 %s.gz", src)

    print(out_file)  # 결과 파일 경로만 표준 출력으로 내보낸다
    return EXIT_OK


def main(argv=None):
    args = parse_args(argv)
    setup_logging(os.environ.get("BATCH_LOG_DIR", "log"), args.verbose)
    os.makedirs(args.out, exist_ok=True)

    lock_file = open(os.path.join(args.out, "daily_sum.lock"), "w")
    try:
        fcntl.flock(lock_file, fcntl.LOCK_EX | fcntl.LOCK_NB)
    except BlockingIOError:
        log.error("이미 실행 중입니다")
        return EXIT_LOCKED

    try:
        rc = run(args)
    except Exception:
        log.exception("처리 중 오류가 발생했습니다")
        rc = EXIT_ERROR
    log.info("종료 (종료 코드 %d)", rc)
    return rc


if __name__ == "__main__":
    sys.exit(main())
