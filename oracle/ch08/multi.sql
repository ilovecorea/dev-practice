SELECT account_no, customer_id, balance
  FROM account
 WHERE customer_id IN (SELECT customer_id FROM customer WHERE birth_date < DATE '1990-01-01')
 ORDER BY account_no;
SELECT account_no, balance
  FROM account
 WHERE balance > ALL (SELECT balance FROM account WHERE product_code = 'SAVING')
 ORDER BY account_no;
SELECT account_no, balance
  FROM account
 WHERE balance > ANY (SELECT balance FROM account WHERE product_code = 'SAVING')
 ORDER BY account_no;
