SELECT account_no, SUM(amount) AS acct_total,
       SUM(SUM(amount)) OVER () AS grand_total
  FROM txn
 GROUP BY account_no
 ORDER BY account_no;
