INSERT INTO customer (customer_name, birth_date)
SELECT '윤가람', DATE '1988-09-30' FROM dual
UNION ALL
SELECT '서도윤', NULL FROM dual;
ROLLBACK;
