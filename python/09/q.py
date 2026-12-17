#!/usr/bin/env python3
"""네 파일을 메모리 DB에 적재하고, 인자로 받은 SQL의 결과를 출력한다."""
import sys
from sqlload import open_db

con = open_db()
cur = con.execute(sys.argv[1])
names = [d[0] for d in cur.description]
rows = [["NULL" if v is None else str(v) for v in r] for r in cur.fetchall()]
widths = [max(len(x) for x in col) for col in zip(names, *rows)]
for line in [names] + rows:
    print("  ".join(v.ljust(w) for v, w in zip(line, widths)).rstrip())
