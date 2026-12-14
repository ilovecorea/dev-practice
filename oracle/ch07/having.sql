SELECT account_no, COUNT(*) AS cnt, SUM(amount) AS total
  FROM txn
 WHERE txn_type = 'DEPOSIT'
 GROUP BY account_no
HAVING COUNT(*) >= 2
 ORDER BY account_no;
SELECT account_no, COUNT(*) AS cnt
  FROM txn
 WHERE COUNT(*) >= 2
 GROUP BY account_no;
