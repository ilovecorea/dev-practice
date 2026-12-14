SELECT TRUNC(txn_at) AS txn_day, COUNT(*) AS cnt
  FROM txn
 WHERE txn_at >= DATE '2026-12-01'
 GROUP BY txn_day
HAVING cnt >= 2
 ORDER BY txn_day;
SELECT product_code, COUNT(*) AS cnt FROM account GROUP BY 1 ORDER BY 1;
ALTER SESSION SET group_by_position_enabled = TRUE;
SELECT product_code, COUNT(*) AS cnt FROM account GROUP BY 1 ORDER BY 1;
SELECT product_code, status, COUNT(*) AS cnt FROM account GROUP BY ALL ORDER BY 1, 2;
SELECT COUNT(*) FROM account GROUP BY ALL, product_code;
