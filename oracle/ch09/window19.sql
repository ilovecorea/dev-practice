WITH t AS (
  SELECT txn_id, TRUNC(txn_at) AS txn_day,
         CASE WHEN txn_type = 'DEPOSIT' THEN amount ELSE -amount END AS net
    FROM txn
   WHERE txn_at >= DATE '2026-12-01'),
d AS (
  SELECT txn_day, SUM(SUM(net)) OVER (ORDER BY txn_day ROWS BETWEEN 1 PRECEDING AND CURRENT ROW) AS sum_2days
    FROM t
   GROUP BY txn_day)
SELECT t.txn_day, t.txn_id, t.net,
       SUM(t.net) OVER (ORDER BY t.txn_day) AS sum_range,
       d.sum_2days,
       COUNT(*) OVER (PARTITION BY t.txn_day) - 1 AS same_day_others
  FROM t JOIN d ON d.txn_day = t.txn_day
 ORDER BY t.txn_day, t.txn_id;
