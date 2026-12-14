SELECT TRUNC(txn_at) AS txn_at, COUNT(*) AS cnt
  FROM txn
 WHERE txn_at >= DATE '2026-12-01' AND txn_at < DATE '2026-12-10'
 GROUP BY txn_at
 ORDER BY 1;
