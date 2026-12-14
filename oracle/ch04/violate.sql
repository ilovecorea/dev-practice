INSERT INTO customer (customer_id, customer_name) VALUES (10, '박세나');
INSERT INTO account (account_no, customer_id, product_code) VALUES ('110-01-000001', 1, 'SAVING');
INSERT INTO account (account_no, product_code) VALUES ('110-01-000003', 'SAVING');
INSERT INTO account (account_no, customer_id, product_code) VALUES ('110-01-000003', 99, 'SAVING');
UPDATE account SET balance = -1000 WHERE account_no = '110-01-000001';
UPDATE account SET status = 'STOP' WHERE account_no = '110-01-000001';
INSERT INTO txn (account_no, txn_type, amount, balance_after)
  VALUES ('110-01-000001', 'DEPOSIT', 0, 500000);
