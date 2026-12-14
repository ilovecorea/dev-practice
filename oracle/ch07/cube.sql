SELECT product_code, status, COUNT(*) AS cnt, GROUPING_ID(product_code, status) AS gid
  FROM account
 GROUP BY CUBE (product_code, status)
 ORDER BY gid, product_code, status;
SELECT product_code, status, COUNT(*) AS cnt
  FROM account
 GROUP BY GROUPING SETS ((product_code), (status), ())
 ORDER BY product_code, status;
