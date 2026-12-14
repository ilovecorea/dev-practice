SELECT account_no, txn_id, txn_type, amount,
       COUNT(*)    OVER (PARTITION BY account_no) AS acct_cnt,
       SUM(amount) OVER (PARTITION BY account_no) AS acct_total
  FROM txn
 WHERE account_no IN ('110-01-000001', '110-01-000002')
 ORDER BY account_no, txn_id;
SELECT account_no, COUNT(*) AS acct_cnt, SUM(amount) AS acct_total
  FROM txn
 WHERE account_no IN ('110-01-000001', '110-01-000002')
 GROUP BY account_no
 ORDER BY account_no;
