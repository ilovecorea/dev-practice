#!/usr/bin/env python3
"""메모리 DB에 적재한 결과를 verify.db 파일로 남긴다."""
import sqlite3
from sqlload import open_db

con = open_db()
dst = sqlite3.connect("verify.db")
con.backup(dst)
for name, cnt in [(n, dst.execute("SELECT COUNT(*) FROM " + n).fetchone()[0])
                  for (n,) in dst.execute("SELECT name FROM sqlite_master"
                                          " WHERE type = 'table' ORDER BY name")]:
    print(name, cnt)
dst.close()
