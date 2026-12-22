INSERT INTO customer (customer_name, birth_date)
VALUES ('한새봄', DATE '1995-04-12');
INSERT INTO customer (customer_name, birth_date)
SELECT '윤가람', DATE '1988-09-30' FROM dual
UNION ALL
SELECT '서도윤', NULL FROM dual;
SELECT customer_id, customer_name, birth_date FROM customer WHERE customer_id >= 6 ORDER BY customer_id;
ROLLBACK;
SELECT COUNT(*) AS cust_cnt FROM customer;
