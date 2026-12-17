import csv
import sys

name, enc = sys.argv[1], sys.argv[2]
with open(name, encoding=enc, newline="") as f:
    reader = csv.DictReader(f)
    print(reader.fieldnames)
    for row in reader:
        print(row["tx_id"], row["memo"])
