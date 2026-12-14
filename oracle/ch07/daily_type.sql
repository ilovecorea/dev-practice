SELECT TRUNC(txn_at) AS txn_day,
       SUM(CASE WHEN txn_type = 'DEPOSIT'  THEN amount ELSE 0 END) AS deposit_total,
       SUM(CASE WHEN txn_type = 'WITHDRAW' THEN amount ELSE 0 END) AS withdraw_total,
       SUM(CASE WHEN txn_type = 'DEPOSIT'  THEN amount ELSE -amount END) AS net_total
  FROM txn
 WHERE txn_at >= DATE '2026-12-01' AND txn_at < DATE '2026-12-10'
 GROUP BY TRUNC(txn_at)
 ORDER BY txn_day;
