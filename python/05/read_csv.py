import csv

with open("trades.csv", encoding="utf-8", newline="") as f:
    reader = csv.reader(f)
    header = next(reader)
    print("헤더:", header)
    for row in reader:
        print(reader.line_num, len(row), row)
