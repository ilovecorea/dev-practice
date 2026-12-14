WITH acct AS (
  SELECT customer_id, COUNT(*) AS acct_cnt, SUM(balance) AS total_balance
    FROM account GROUP BY customer_id
), tx AS (
  SELECT a.customer_id, COUNT(*) AS txn_cnt
    FROM account a JOIN txn x ON x.account_no = a.account_no
   GROUP BY a.customer_id
)
SELECT c.customer_name, acct.acct_cnt, acct.total_balance, NVL(tx.txn_cnt, 0) AS txn_cnt
  FROM customer c
  JOIN acct ON acct.customer_id = c.customer_id
  LEFT JOIN tx ON tx.customer_id = c.customer_id
 ORDER BY c.customer_id;
WITH daily AS (
  SELECT TRUNC(txn_at) AS txn_day, SUM(CASE WHEN txn_type = 'DEPOSIT' THEN amount ELSE -amount END) AS net_total
    FROM txn
   WHERE txn_at >= DATE '2026-12-01'
   GROUP BY TRUNC(txn_at)
), stat AS (
  SELECT AVG(net_total) AS avg_net FROM daily
)
SELECT d.txn_day, d.net_total, ROUND(s.avg_net) AS avg_net
  FROM daily d CROSS JOIN stat s
 WHERE d.net_total < s.avg_net
 ORDER BY d.txn_day;
