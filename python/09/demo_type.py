import sqlite3

con = sqlite3.connect(":memory:")
con.execute("CREATE TABLE t (no_int INTEGER, no_text TEXT, amt_int INTEGER, amt_none)")
# csv 모듈이 돌려주는 값은 모두 문자열이다
con.execute("INSERT INTO t VALUES (?, ?, ?, ?)",
            ("010200000001", "010200000001", "474000", "474000"))
for row in con.execute("SELECT no_int, typeof(no_int), no_text, typeof(no_text),"
                       " typeof(amt_int), typeof(amt_none) FROM t"):
    print(row)
print(con.execute("SELECT amt_int = 474000, amt_none = 474000 FROM t").fetchone())
