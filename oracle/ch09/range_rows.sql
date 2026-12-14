SELECT txn_day, txn_id, net,
       SUM(net) OVER (ORDER BY txn_day) AS sum_default,
       SUM(net) OVER (ORDER BY txn_day ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS sum_rows,
       SUM(net) OVER (ORDER BY txn_day, txn_id) AS sum_unique
  FROM (SELECT txn_id, TRUNC(txn_at) AS txn_day,
               CASE WHEN txn_type = 'DEPOSIT' THEN amount ELSE -amount END AS net
          FROM txn
         WHERE txn_at >= DATE '2026-12-01')
 ORDER BY txn_day, txn_id;
