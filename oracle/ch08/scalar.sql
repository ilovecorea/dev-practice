SELECT a.account_no, a.balance,
       (SELECT c.customer_name FROM customer c WHERE c.customer_id = a.customer_id) AS customer_name,
       (SELECT COUNT(*) FROM txn t WHERE t.account_no = a.account_no) AS txn_cnt
  FROM account a
 ORDER BY a.account_no;
