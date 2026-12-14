SELECT SUM(balance) AS total_balance FROM account WHERE customer_id = 1;
SELECT SUM(a.balance) AS total_balance, COUNT(*) AS rows_joined
  FROM account a JOIN txn t ON t.account_no = a.account_no WHERE a.customer_id = 1;
SELECT a.account_no, a.balance, t.txn_id
  FROM account a JOIN txn t ON t.account_no = a.account_no WHERE a.customer_id = 1 ORDER BY t.txn_id;
