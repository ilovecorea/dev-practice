SELECT memo, GROUPING(memo) AS g, COUNT(*) AS cnt
  FROM txn
 WHERE txn_type = 'DEPOSIT' AND txn_at >= DATE '2026-11-01'
 GROUP BY ROLLUP (memo)
 ORDER BY g, memo;
