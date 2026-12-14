SELECT c.customer_id, c.customer_name
  FROM customer c
 WHERE NOT EXISTS (SELECT 1 FROM account a WHERE a.customer_id = c.customer_id)
 ORDER BY c.customer_id;
SELECT c.customer_id, c.customer_name
  FROM customer c
 WHERE EXISTS (SELECT 1
                 FROM account a JOIN txn t ON t.account_no = a.account_no
                WHERE a.customer_id = c.customer_id
                  AND t.txn_at >= DATE '2026-12-01')
 ORDER BY c.customer_id;
SELECT c.customer_id, c.customer_name
  FROM customer c JOIN account a ON a.customer_id = c.customer_id
                  JOIN txn t ON t.account_no = a.account_no
 WHERE t.txn_at >= DATE '2026-12-01'
 ORDER BY c.customer_id;
