INSERT INTO customer (customer_name, birth_date) VALUES ('한새봄', DATE '1995-04-12');
INSERT INTO account (account_no, customer_id, product_code, balance, interest_rate, status, opened_on)
SELECT '110-01-' || LPAD(account_no_seq.NEXTVAL, 6, '0'), customer_id, 'SAVING', 0, 0.1, 'ACTIVE', DATE '2026-12-10'
  FROM customer
 WHERE customer_name = '한새봄';
COMMIT;
SELECT c.customer_id, c.customer_name, a.account_no, a.balance
  FROM customer c JOIN account a ON a.customer_id = c.customer_id
 WHERE c.customer_name = '한새봄';
