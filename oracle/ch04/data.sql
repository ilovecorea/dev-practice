INSERT INTO customer (customer_name, birth_date) VALUES ('김하나', DATE '1985-03-14');
INSERT INTO customer (customer_name, birth_date) VALUES ('이두리', DATE '1992-11-02');
INSERT INTO account (account_no, customer_id, product_code, balance, interest_rate, opened_on)
  VALUES ('110-01-000001', 1, 'SAVING', 500000, 2.5, DATE '2026-01-05');
INSERT INTO account (account_no, customer_id, product_code, interest_rate)
  VALUES ('110-01-000002', 2, 'SAVING', 2.5);
COMMIT;
SELECT customer_id, customer_name, TO_CHAR(birth_date, 'YYYY-MM-DD') AS birth_date FROM customer;
SELECT account_no, customer_id, balance, interest_rate, status,
       TO_CHAR(opened_on, 'YYYY-MM-DD') AS opened_on
  FROM account;
