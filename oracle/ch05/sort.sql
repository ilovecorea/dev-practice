SELECT customer_name, TO_CHAR(birth_date, 'YYYY-MM-DD') AS birth FROM customer ORDER BY birth_date;
SELECT customer_name, TO_CHAR(birth_date, 'YYYY-MM-DD') AS birth FROM customer ORDER BY birth_date DESC;
SELECT customer_name, TO_CHAR(birth_date, 'YYYY-MM-DD') AS birth FROM customer ORDER BY birth_date DESC NULLS LAST;
SELECT account_no, product_code, balance AS bal FROM account ORDER BY product_code, bal DESC;
