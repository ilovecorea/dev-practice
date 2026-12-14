SELECT t.txn_id, c.customer_name, t.account_no, t.txn_type, t.amount, TO_CHAR(t.txn_at, 'MM-DD HH24:MI') AS txn_at
  FROM txn t
  JOIN account a ON a.account_no = t.account_no
  JOIN customer c ON c.customer_id = a.customer_id
 WHERE t.txn_at >= TIMESTAMP '2026-12-01 00:00:00'
 ORDER BY t.txn_at;
