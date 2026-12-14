SELECT txn_id, amount FROM txn WHERE ROW_NUMBER() OVER (ORDER BY amount DESC) <= 3;
SELECT txn_id, ROW_NUMBER() OVER () AS rn FROM txn;
SELECT account_no, SUM(amount) OVER (PARTITION BY account_no) AS total FROM txn GROUP BY account_no;
