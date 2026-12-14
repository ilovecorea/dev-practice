SELECT customer_name, birth_date FROM customer WHERE birth_date = NULL;
SELECT customer_name, birth_date FROM customer WHERE birth_date IS NULL;
SELECT COUNT(*) AS all_rows, COUNT(memo) AS memo_rows FROM txn;
SELECT COUNT(*) FROM txn WHERE memo <> '급여';
SELECT COUNT(*) FROM txn WHERE memo <> '급여' OR memo IS NULL;
