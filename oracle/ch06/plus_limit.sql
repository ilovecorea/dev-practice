SELECT c.customer_name, a.account_no FROM customer c, account a WHERE a.customer_id(+) = c.customer_id(+);
SELECT c.customer_name, a.account_no, t.txn_id
  FROM customer c JOIN account a ON a.customer_id = c.customer_id, txn t
 WHERE t.account_no(+) = a.account_no;
