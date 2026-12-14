SELECT c.customer_name, b.acct_cnt, b.total_balance, NVL(t.txn_cnt, 0) AS txn_cnt
  FROM customer c
  JOIN (SELECT customer_id, COUNT(*) AS acct_cnt, SUM(balance) AS total_balance
          FROM account GROUP BY customer_id) b ON b.customer_id = c.customer_id
  LEFT JOIN (SELECT a.customer_id, COUNT(*) AS txn_cnt
               FROM account a JOIN txn x ON x.account_no = a.account_no
              GROUP BY a.customer_id) t ON t.customer_id = c.customer_id
 ORDER BY c.customer_id;
SELECT c.customer_name, COUNT(DISTINCT a.account_no) AS acct_cnt, SUM(a.balance) AS total_balance, COUNT(x.txn_id) AS txn_cnt
  FROM customer c JOIN account a ON a.customer_id = c.customer_id
  LEFT JOIN txn x ON x.account_no = a.account_no
 GROUP BY c.customer_id, c.customer_name
 ORDER BY c.customer_id;
