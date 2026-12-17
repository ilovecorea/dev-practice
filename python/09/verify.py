#!/usr/bin/env python3
"""원천 파일과 DB에서 내린 파일을 대조하고 업무 규칙을 검증한다.

종료 코드: 0 모두 일치, 1 차이 있음, 2 파일을 적재하지 못함
"""
import csv
import sqlite3
import sys

from sqlload import open_db

CHECKS = [
    ("일자별 건수와 합계", """
        SELECT s.tx_date, s.cnt, d.cnt, s.total, d.total
          FROM (SELECT tx_date, COUNT(*) AS cnt, SUM(amount) AS total
                  FROM src_tx GROUP BY tx_date) s
          LEFT JOIN (SELECT tx_date, COUNT(*) AS cnt, SUM(amount) AS total
                       FROM db_tx GROUP BY tx_date) d USING (tx_date)
         WHERE s.cnt IS NOT d.cnt OR s.total IS NOT d.total"""),
    ("원천에만 있는 거래", """
        SELECT s.tx_id, s.acct_no, s.amount
          FROM src_tx s LEFT JOIN db_tx d ON d.tx_id = s.tx_id
         WHERE d.tx_id IS NULL"""),
    ("DB에만 있는 거래", """
        SELECT d.tx_id, d.acct_no, d.amount
          FROM db_tx d LEFT JOIN src_tx s ON s.tx_id = d.tx_id
         WHERE s.tx_id IS NULL"""),
    ("값이 다른 거래", """
        SELECT s.tx_id, s.amount, d.amount
          FROM src_tx s JOIN db_tx d ON d.tx_id = s.tx_id
         WHERE s.acct_no IS NOT d.acct_no OR s.tx_date IS NOT d.tx_date
            OR s.tx_type IS NOT d.tx_type OR s.amount IS NOT d.amount"""),
    ("값이 다른 계좌", """
        SELECT acct_no FROM (SELECT * FROM src_account
                             EXCEPT SELECT * FROM db_account)"""),
    ("잔액과 거래 합계가 다른 계좌", """
        SELECT a.acct_no, a.balance,
               COALESCE(SUM(CASE t.tx_type WHEN 'D' THEN t.amount
                                           ELSE -t.amount END), 0) AS tx_sum
          FROM db_account a LEFT JOIN db_tx t ON t.acct_no = a.acct_no
         GROUP BY a.acct_no, a.balance
        HAVING a.balance <> tx_sum"""),
    ("해지 정보가 맞지 않는 계좌", """
        SELECT acct_no, close_date, balance FROM db_account
         WHERE status = 'C' AND (close_date IS NULL OR balance <> 0)"""),
    ("계좌가 없는 거래", """
        SELECT t.tx_id, t.acct_no
          FROM db_tx t LEFT JOIN db_account a ON a.acct_no = t.acct_no
         WHERE a.acct_no IS NULL"""),
]


def main():
    try:
        con = open_db()
    except (OSError, ValueError, sqlite3.Error) as e:
        print("적재 실패: %s" % e, file=sys.stderr)
        return 2

    total = 0
    with open("verify_report.csv", "w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)
        writer.writerow(["check", "detail"])
        for name, sql in CHECKS:
            rows = con.execute(sql).fetchall()
            print("%3d건  %s" % (len(rows), name))
            for row in rows:
                writer.writerow([name] + ["NULL" if v is None else v for v in row])
            total += len(rows)

    print("차이 %d건, 상세는 verify_report.csv" % total)
    return 1 if total else 0


if __name__ == "__main__":
    sys.exit(main())
