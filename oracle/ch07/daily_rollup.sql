SELECT CASE WHEN GROUPING(TRUNC(txn_at)) = 1 THEN '합계'
            ELSE TO_CHAR(TRUNC(txn_at), 'YYYY-MM-DD') END AS txn_day,
       COUNT(*) AS cnt,
       SUM(CASE WHEN txn_type = 'DEPOSIT'  THEN amount ELSE 0 END) AS deposit_total,
       SUM(CASE WHEN txn_type = 'WITHDRAW' THEN amount ELSE 0 END) AS withdraw_total
  FROM txn
 WHERE txn_at >= DATE '2026-12-01' AND txn_at < DATE '2026-12-10'
 GROUP BY ROLLUP (TRUNC(txn_at))
 ORDER BY GROUPING(TRUNC(txn_at)), TRUNC(txn_at);
