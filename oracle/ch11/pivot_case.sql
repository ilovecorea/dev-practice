SELECT account_no,
       SUM(CASE txn_type WHEN 'DEPOSIT'  THEN amount END) AS dep_amt,
       SUM(CASE txn_type WHEN 'WITHDRAW' THEN amount END) AS wd_amt
  FROM txn
 WHERE txn_at >= DATE '2026-11-01'
 GROUP BY account_no
 ORDER BY account_no;
