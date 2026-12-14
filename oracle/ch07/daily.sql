SELECT TRUNC(txn_at) AS txn_day, COUNT(*) AS cnt, SUM(amount) AS total
  FROM txn
 WHERE txn_at >= DATE '2026-11-30' AND txn_at < DATE '2026-12-10'
 GROUP BY TRUNC(txn_at)
 ORDER BY txn_day;
SELECT txn_at, COUNT(*) AS cnt
  FROM txn
 WHERE txn_at >= DATE '2026-11-30' AND txn_at < DATE '2026-12-10'
 GROUP BY txn_at
 ORDER BY txn_at;
