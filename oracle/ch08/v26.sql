SELECT v.code, v.name_ko, NVL(a.cnt, 0) AS cnt
  FROM (VALUES ('SAVING', '저축예금'), ('TERM', '정기예금'), ('CHECKING', '입출금'), ('INSTALL', '적금')) v (code, name_ko)
  LEFT JOIN (SELECT product_code, COUNT(*) AS cnt FROM account GROUP BY product_code) a ON a.product_code = v.code
 ORDER BY v.code;
WITH cust AS (
  WITH acct AS (SELECT customer_id, SUM(balance) AS total_balance FROM account GROUP BY customer_id)
  SELECT c.customer_name, acct.total_balance
    FROM customer c JOIN acct ON acct.customer_id = c.customer_id
)
SELECT * FROM cust WHERE total_balance >= 1000000 ORDER BY total_balance DESC;
