"""원천 파일과 DB에서 내린 파일을 sqlite3 테이블에 적재한다."""
import csv
import sqlite3

ACCOUNT_COLS = ("acct_no TEXT, branch TEXT, open_date TEXT, status TEXT,"
                " close_date TEXT, balance INTEGER")
TX_COLS = "tx_id TEXT, acct_no TEXT, tx_date TEXT, tx_type TEXT, amount INTEGER"

# 테이블 이름: (CSV 파일, 열 정의)
TABLES = {
    "src_account": ("src_account.csv", ACCOUNT_COLS),
    "src_tx": ("src_tx.csv", TX_COLS),
    "db_account": ("db_account.csv", ACCOUNT_COLS),
    "db_tx": ("db_tx.csv", TX_COLS),
}


def load_csv(con, table, path, columns):
    names = [c.split()[0].upper() for c in columns.split(",")]
    with open(path, newline="", encoding="utf-8") as f:
        # 19c의 SQL*Plus는 열 이름 줄 앞에 빈 줄을 넣으므로 건너뛴다
        reader = (row for row in csv.reader(f) if row)
        header = next(reader, None)
        if header != names:
            raise ValueError("%s: 헤더가 다릅니다: %s" % (path, header))
        # 빈 값은 NULL(None)로 바꿔 적재한다
        rows = [[v if v != "" else None for v in row] for row in reader]
    con.execute("CREATE TABLE %s (%s)" % (table, columns))
    marks = ",".join("?" * len(names))
    con.executemany("INSERT INTO %s VALUES (%s)" % (table, marks), rows)
    return len(rows)


def open_db(path=":memory:"):
    con = sqlite3.connect(path)
    for table, (fname, columns) in TABLES.items():
        load_csv(con, table, fname, columns)
    con.commit()
    return con
