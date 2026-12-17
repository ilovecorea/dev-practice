"""명령행 진입점: python3 recon.pyz A.csv B.csv [--xlsx 보고서.xlsx]

종료 코드: 0 일치, 1 차이 있음, 2 처리 실패
"""
import argparse
import sys

from recon import __version__
from recon.core import compare, read_amounts


def write_xlsx(path, a, b, only_a, only_b, diff):
    import openpyxl  # 엑셀 보고서를 만들 때만 불러온다

    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "차이"
    ws.append(["구분", "거래 번호", "A 금액", "B 금액"])
    for k in only_a:
        ws.append(["A에만 있음", k, a[k], None])
    for k in only_b:
        ws.append(["B에만 있음", k, None, b[k]])
    for k in diff:
        ws.append(["금액 다름", k, a[k], b[k]])
    wb.save(path)


def main(argv=None):
    p = argparse.ArgumentParser(prog="recon")
    p.add_argument("a")
    p.add_argument("b")
    p.add_argument("--xlsx", help="차이 목록을 저장할 엑셀 파일")
    p.add_argument("--version", action="version", version=__version__)
    args = p.parse_args(argv)

    try:
        a = read_amounts(args.a)
        b = read_amounts(args.b)
        only_a, only_b, diff = compare(a, b)
        print("A %d건, B %d건, A에만 %d건, B에만 %d건, 금액 다름 %d건"
              % (len(a), len(b), len(only_a), len(only_b), len(diff)))
        if args.xlsx:
            write_xlsx(args.xlsx, a, b, only_a, only_b, diff)
            print("보고서:", args.xlsx)
    except (OSError, ValueError, ImportError) as e:
        print("처리 실패: %s" % e, file=sys.stderr)
        return 2
    return 1 if (only_a or only_b or diff) else 0
