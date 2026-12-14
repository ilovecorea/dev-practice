SELECT txn_id, txn_at, txn_type, amount, balance_after,
       LAG(balance_after) OVER (ORDER BY txn_at) AS prev_balance,
       LAG(balance_after, 1, 0) OVER (ORDER BY txn_at) AS prev_balance0,
       LEAD(txn_at) OVER (ORDER BY txn_at) AS next_txn_at
  FROM txn
 WHERE account_no = '110-01-000006'
 ORDER BY txn_at;
SELECT txn_id, account_no, balance_after, prev_balance, amount
  FROM (SELECT txn_id, account_no, txn_type, amount, balance_after,
               LAG(balance_after, 1, 0) OVER (PARTITION BY account_no ORDER BY txn_at) AS prev_balance
          FROM txn)
 WHERE balance_after <> prev_balance + CASE WHEN txn_type = 'DEPOSIT' THEN amount ELSE -amount END;
