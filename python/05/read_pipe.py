import csv

with open("trades_pipe.txt", encoding="utf-8", newline="") as f:
    for row in csv.reader(f, delimiter="|"):
        print(len(row), row)
