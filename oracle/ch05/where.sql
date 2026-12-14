SELECT account_no, status FROM account WHERE status = 'active';
SELECT account_no, balance FROM account WHERE balance BETWEEN 100000 AND 1000000;
SELECT account_no, product_code FROM account WHERE product_code IN ('TERM', 'CHECKING');
SELECT customer_name FROM customer WHERE customer_name LIKE '%하%';
SELECT txn_id, memo FROM txn WHERE memo LIKE '%신규';
