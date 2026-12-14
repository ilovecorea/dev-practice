SELECT account_no FROM account WHERE (customer_id, status) = (SELECT customer_id FROM customer WHERE customer_id = 1);
SELECT account_no FROM account WHERE customer_id IN (SELECT customer_id FROM customer ORDER BY customer_id);
SELECT account_no, (SELECT txn_id FROM txn t WHERE t.account_no = a.account_no) AS txn_id FROM account a;
