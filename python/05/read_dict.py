import csv
from decimal import Decimal

total = Decimal("0")
with open("trades.csv", encoding="utf-8", newline="") as f:
    for row in csv.DictReader(f):
        if row["amount"] == "":
            print("금액 없음:", row["tx_id"])
            continue
        amount = Decimal(row["amount"])
        total += amount
        print(row["tx_id"], row["branch"], f"{amount:>12,}", repr(row["memo"]))
print("합계:", f"{total:,}")
