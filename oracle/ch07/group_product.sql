SELECT product_code, COUNT(*) AS cnt, SUM(balance) AS total_balance
  FROM account
 GROUP BY product_code
 ORDER BY product_code;
SELECT product_code, status, COUNT(*) AS cnt
  FROM account
 GROUP BY product_code;
