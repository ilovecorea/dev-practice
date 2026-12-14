SELECT c.customer_name, a.account_no
  FROM customer c LEFT JOIN account a ON a.customer_id = c.customer_id
 ORDER BY c.customer_id, a.account_no;
SELECT c.customer_name, a.account_no
  FROM customer c, account a
 WHERE a.customer_id(+) = c.customer_id
 ORDER BY c.customer_id, a.account_no;
SELECT c.customer_name
  FROM customer c LEFT JOIN account a ON a.customer_id = c.customer_id
 WHERE a.account_no IS NULL;
