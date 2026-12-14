SELECT account_no, product_code, balance
  FROM account
 WHERE balance > (SELECT AVG(balance) FROM account WHERE status = 'ACTIVE')
 ORDER BY account_no;
SELECT ROUND(AVG(balance)) AS avg_active FROM account WHERE status = 'ACTIVE';
SELECT account_no, balance
  FROM account
 WHERE customer_id = (SELECT customer_id FROM customer WHERE birth_date < DATE '1990-01-01');
SELECT account_no, balance
  FROM account
 WHERE customer_id = (SELECT customer_id FROM customer WHERE customer_name = '없는고객');
