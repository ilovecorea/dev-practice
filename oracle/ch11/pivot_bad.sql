SELECT *
  FROM (SELECT account_no, txn_type, amount, txn_id
          FROM txn
         WHERE txn_at >= DATE '2026-11-01'
           AND account_no = '110-01-000006')
 PIVOT (SUM(amount) FOR txn_type IN ('DEPOSIT' AS dep, 'WITHDRAW' AS wd))
 ORDER BY txn_id;
