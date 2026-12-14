SELECT txn_day, txn_id, net,
       SUM(net) OVER w AS sum_range,
       SUM(net) OVER (w GROUPS BETWEEN 1 PRECEDING AND CURRENT ROW) AS sum_2days,
       COUNT(*) OVER (w RANGE CURRENT ROW EXCLUDE CURRENT ROW) AS same_day_others
  FROM (SELECT txn_id, TRUNC(txn_at) AS txn_day,
               CASE WHEN txn_type = 'DEPOSIT' THEN amount ELSE -amount END AS net
          FROM txn
         WHERE txn_at >= DATE '2026-12-01')
WINDOW w AS (ORDER BY txn_day)
 ORDER BY txn_day, txn_id;
