SELECT *
  FROM (SELECT account_no, txn_type, amount
          FROM txn
         WHERE txn_at >= DATE '2026-11-01')
 PIVOT (SUM(amount) AS amt, COUNT(*) AS cnt
        FOR txn_type IN ('DEPOSIT' AS dep, 'WITHDRAW' AS wd))
 ORDER BY account_no;
