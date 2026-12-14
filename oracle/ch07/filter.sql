SELECT TRUNC(txn_at) AS txn_day,
       SUM(amount) FILTER (WHERE txn_type = 'DEPOSIT')  AS deposit_total,
       SUM(amount) FILTER (WHERE txn_type = 'WITHDRAW') AS withdraw_total,
       COUNT(*)    FILTER (WHERE txn_type = 'WITHDRAW') AS withdraw_cnt
  FROM txn
 WHERE txn_at >= DATE '2026-12-01' AND txn_at < DATE '2026-12-10'
 GROUP BY TRUNC(txn_at)
 ORDER BY txn_day;
