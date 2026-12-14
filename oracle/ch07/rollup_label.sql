SELECT CASE WHEN GROUPING(product_code) = 1 THEN '총계' ELSE product_code END AS product,
       CASE WHEN GROUPING(product_code) = 1 THEN NULL
            WHEN GROUPING(status) = 1 THEN '소계'
            ELSE status END AS status_name,
       COUNT(*) AS cnt, SUM(balance) AS total_balance
  FROM account
 GROUP BY ROLLUP (product_code, status)
 ORDER BY GROUPING(product_code), product_code, GROUPING(status), status;
