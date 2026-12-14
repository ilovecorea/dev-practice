INSERT INTO customer (customer_name, birth_date) VALUES ('한새봄', DATE '1998-09-09');
COMMIT;
SELECT customer_id, customer_name FROM customer WHERE customer_id = 6;
