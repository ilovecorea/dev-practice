import csv

# 엑셀에서 열 CSV 두 벌: UTF-8에 BOM을 붙인 것과 CP949로 인코딩한 것
for name, enc in (("excel_bom.csv", "utf-8-sig"), ("excel_cp949.csv", "cp949")):
    with open("trades.csv", encoding="utf-8", newline="") as src, \
            open(name, "w", encoding=enc, newline="") as dst:
        csv.writer(dst).writerows(csv.reader(src))
