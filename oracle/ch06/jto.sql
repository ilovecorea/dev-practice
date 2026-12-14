SELECT t.txn_id, c.customer_name, t.account_no, t.amount
  FROM txn t JOIN TO ONE (account a, customer c)
 WHERE t.txn_at >= TIMESTAMP '2026-12-08 00:00:00' ORDER BY t.txn_id;
SELECT a.account_no, a.balance, t.txn_id FROM account a JOIN TO ONE (txn t ON t.account_no = a.account_no) WHERE a.customer_id = 1;
SELECT COUNT(*) FROM customer c JOIN TO ONE (account a ON 1 = 1);
