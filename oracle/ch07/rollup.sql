SELECT product_code, status, COUNT(*) AS cnt, SUM(balance) AS total_balance
  FROM account
 GROUP BY ROLLUP (product_code, status)
 ORDER BY product_code, status;
