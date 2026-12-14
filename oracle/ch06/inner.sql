SELECT c.customer_name, a.account_no, a.product_code
  FROM customer c JOIN account a ON a.customer_id = c.customer_id
 ORDER BY a.account_no;
SELECT c.customer_name, a.account_no, a.product_code
  FROM customer c, account a
 WHERE a.customer_id = c.customer_id
 ORDER BY a.account_no;
