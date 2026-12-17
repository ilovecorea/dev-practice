#!/usr/bin/env python3
"""원천 파일(계좌, 거래)과 Oracle 적재용 INSERT 문을 만든다."""
import csv
import random
from datetime import date, timedelta

random.seed(20261216)
BRANCHES = ["0101", "0102", "0103", "0104"]

accounts = []
txs = []
tx_seq = 0
for i in range(1, 41):
    branch = BRANCHES[i % len(BRANCHES)]
    acct_no = branch + "%08d" % i
    open_date = date(2026, 1, 1) + timedelta(days=random.randrange(300))
    balance = 0
    for d in range(1, 16):
        if random.random() < 0.6:
            continue
        tx_seq += 1
        amount = random.choice([1000, 5000, 10000, 30000, 50000, 120000, 300000])
        tx_type = "D" if balance < amount or random.random() < 0.6 else "W"
        balance += amount if tx_type == "D" else -amount
        txs.append(["T%09d" % tx_seq, acct_no, "2026-12-%02d" % d, tx_type, amount])
    status, close_date = "A", ""
    if i % 13 == 0:
        # 해지 계좌: 잔액을 모두 출금하고 해지한다
        tx_seq += 1
        txs.append(["T%09d" % tx_seq, acct_no, "2026-12-15", "W", balance])
        balance, status, close_date = 0, "C", "2026-12-15"
    accounts.append([acct_no, branch, open_date.isoformat(), status, close_date, balance])

with open("src_account.csv", "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f)
    w.writerow(["ACCT_NO", "BRANCH", "OPEN_DATE", "STATUS", "CLOSE_DATE", "BALANCE"])
    w.writerows(accounts)
with open("src_tx.csv", "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f)
    w.writerow(["TX_ID", "ACCT_NO", "TX_DATE", "TX_TYPE", "AMOUNT"])
    w.writerows(txs)

with open("load.sql", "w", encoding="utf-8") as f:
    f.write("ALTER SESSION SET CONTAINER = FREEPDB1;\n")
    f.write("ALTER SESSION SET CURRENT_SCHEMA = lab;\n")
    f.write("SET FEEDBACK OFF\n")
    for a in accounts:
        close = "DATE '%s'" % a[4] if a[4] else "NULL"
        f.write("INSERT INTO account VALUES ('%s','%s',DATE '%s','%s',%s,%d);\n"
                % (a[0], a[1], a[2], a[3], close, a[5]))
    for t in txs:
        f.write("INSERT INTO tx VALUES ('%s','%s',DATE '%s','%s',%d);\n" % tuple(t))
    f.write("COMMIT;\nEXIT\n")

print("계좌 %d건, 거래 %d건" % (len(accounts), len(txs)))
