UPDATE product_group SET parent_code = 'SAVING' WHERE group_code = 'DEP';
SELECT LEVEL AS lv, group_code
  FROM product_group
 START WITH group_code = 'DEP'
CONNECT BY PRIOR group_code = parent_code;
SELECT LEVEL AS lv, group_code, CONNECT_BY_ISCYCLE AS is_cycle
  FROM product_group
 START WITH group_code = 'DEP'
CONNECT BY NOCYCLE PRIOR group_code = parent_code;
ROLLBACK;
