SELECT LPAD(' ', (LEVEL - 1) * 2) || g.group_name AS tree, r.acct_cnt, r.total_balance
  FROM product_group g
  JOIN (SELECT t.root_code, COUNT(a.account_no) AS acct_cnt, NVL(SUM(a.balance), 0) AS total_balance
          FROM (SELECT CONNECT_BY_ROOT group_code AS root_code, group_code
                  FROM product_group
                CONNECT BY PRIOR group_code = parent_code) t
          LEFT JOIN account a ON a.product_code = t.group_code AND a.status <> 'CLOSED'
         GROUP BY t.root_code) r
    ON r.root_code = g.group_code
 START WITH g.parent_code IS NULL
CONNECT BY PRIOR g.group_code = g.parent_code
 ORDER SIBLINGS BY g.sort_no;
