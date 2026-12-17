import csv
import sys

# 인자: 줄 끝(crlf 또는 lf)과 따옴표 방식(minimal 또는 all)
terminator = "\r\n" if sys.argv[1] == "crlf" else "\n"
quoting = csv.QUOTE_ALL if sys.argv[2] == "all" else csv.QUOTE_MINIMAL

with open("trades.csv", encoding="utf-8", newline="") as src, \
        open("out.csv", "w", encoding="utf-8", newline="") as dst:
    writer = csv.DictWriter(dst, fieldnames=["tx_id", "amount", "memo"],
                            extrasaction="ignore",
                            lineterminator=terminator, quoting=quoting)
    writer.writeheader()
    for row in csv.DictReader(src):
        writer.writerow(row)
