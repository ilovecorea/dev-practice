WITH p AS (
  SELECT *
    FROM (SELECT account_no, txn_type, amount
            FROM txn
           WHERE txn_at >= DATE '2026-11-01'
             AND account_no = '110-01-000007')
   PIVOT (SUM(amount) FOR txn_type IN ('DEPOSIT' AS dep_amt, 'WITHDRAW' AS wd_amt))
)
SELECT account_no, txn_type, amount
  FROM p
UNPIVOT INCLUDE NULLS (amount FOR txn_type IN (dep_amt AS 'DEPOSIT', wd_amt AS 'WITHDRAW'));
