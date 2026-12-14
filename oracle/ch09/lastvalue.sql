SELECT txn_id, txn_at, balance_after,
       FIRST_VALUE(balance_after) OVER (ORDER BY txn_at) AS first_bal,
       LAST_VALUE(balance_after)  OVER (ORDER BY txn_at) AS last_bal_default,
       LAST_VALUE(balance_after)  OVER (ORDER BY txn_at
                                        ROWS BETWEEN UNBOUNDED PRECEDING AND UNBOUNDED FOLLOWING) AS last_bal_all
  FROM txn
 WHERE account_no = '110-01-000002'
 ORDER BY txn_at;
