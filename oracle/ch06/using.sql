SELECT customer_id, customer_name, account_no FROM customer JOIN account USING (customer_id) WHERE customer_id = 1;
SELECT customer_id, customer_name, account_no FROM customer c JOIN account a ON a.customer_id = c.customer_id WHERE c.customer_id = 1;
