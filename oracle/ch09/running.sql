SELECT account_no, txn_at, txn_type, amount, balance_after,
       SUM(CASE WHEN txn_type = 'DEPOSIT' THEN amount ELSE -amount END)
         OVER (PARTITION BY account_no ORDER BY txn_at) AS running_balance
  FROM txn
 WHERE account_no IN ('110-01-000001', '110-01-000006')
 ORDER BY account_no, txn_at;
SELECT COUNT(*) AS mismatch
  FROM (SELECT balance_after,
               SUM(CASE WHEN txn_type = 'DEPOSIT' THEN amount ELSE -amount END)
                 OVER (PARTITION BY account_no ORDER BY txn_at) AS running_balance
          FROM txn)
 WHERE balance_after <> running_balance;
