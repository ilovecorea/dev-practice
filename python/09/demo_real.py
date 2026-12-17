import sqlite3
from decimal import Decimal

con = sqlite3.connect(":memory:")
con.execute("CREATE TABLE fx (amt_real REAL, amt_text TEXT, amt_cent INTEGER)")
# 외화 금액 0.10달러 거래 10건
rows = [("0.10", "0.10", 10)] * 10
con.executemany("INSERT INTO fx VALUES (?, ?, ?)", rows)

print(con.execute("SELECT SUM(amt_real), SUM(amt_real) = 1.0 FROM fx").fetchone())
print(con.execute("SELECT SUM(amt_cent) FROM fx").fetchone())
total = sum(Decimal(v) for (v,) in con.execute("SELECT amt_text FROM fx"))
print(total, total == Decimal("1.00"))
