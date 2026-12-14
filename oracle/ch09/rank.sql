SELECT txn_id, account_no, amount,
       ROW_NUMBER() OVER (ORDER BY amount DESC) AS rn,
       RANK()       OVER (ORDER BY amount DESC) AS rnk,
       DENSE_RANK() OVER (ORDER BY amount DESC) AS drnk
  FROM txn
 WHERE txn_at >= DATE '2026-11-01'
 ORDER BY amount DESC, txn_id;
