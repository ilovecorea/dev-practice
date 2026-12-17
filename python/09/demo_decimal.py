import sqlite3
import sys
from decimal import Decimal

if "--adapt" in sys.argv:
    # Decimal 값을 문자열로 바꿔 넘기게 등록한다
    sqlite3.register_adapter(Decimal, str)

con = sqlite3.connect(":memory:")
con.execute("CREATE TABLE fx (amt TEXT)")
con.execute("INSERT INTO fx VALUES (?)", (Decimal("0.10"),))
print(con.execute("SELECT amt, typeof(amt) FROM fx").fetchone())
