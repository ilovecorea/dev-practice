SELECT LEVEL AS lv,
       LPAD(' ', (LEVEL - 1) * 2) || group_name AS tree,
       group_code,
       CONNECT_BY_ISLEAF AS is_leaf,
       SYS_CONNECT_BY_PATH(group_code, '/') AS path
  FROM product_group
 START WITH parent_code IS NULL
CONNECT BY PRIOR group_code = parent_code
 ORDER SIBLINGS BY sort_no;
