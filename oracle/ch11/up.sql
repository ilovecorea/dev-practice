SELECT LEVEL AS lv, group_code, group_name
  FROM product_group
 START WITH group_code = 'TERM'
CONNECT BY group_code = PRIOR parent_code;
