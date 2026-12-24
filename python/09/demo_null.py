import csv
import sqlite3

con = sqlite3.connect(":memory:")
con.execute("CREATE TABLE a (acct_no TEXT, branch TEXT, open_date TEXT,"
            " status TEXT, close_date TEXT, balance INTEGER)")
with open("db_account.csv", newline="", encoding="utf-8") as f:
    # 19c의 SQL*Plus는 열 이름 줄 앞에 빈 줄을 넣으므로 건너뛴다
    reader = (row for row in csv.reader(f) if row)
    next(reader)
    con.executemany("INSERT INTO a VALUES (?,?,?,?,?,?)", reader)

sql = "SELECT COUNT(*) FROM a WHERE status = 'C' AND close_date IS NULL"
print("IS NULL:", con.execute(sql).fetchone()[0])
sql = "SELECT COUNT(*) FROM a WHERE status = 'C' AND close_date = ''"
print("= '':", con.execute(sql).fetchone()[0])
