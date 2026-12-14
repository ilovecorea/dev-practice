WITH tree (group_code, group_name, sort_no, lv, path) AS (
  SELECT group_code, group_name, sort_no, 1, group_code
    FROM product_group
   WHERE parent_code IS NULL
  UNION ALL
  SELECT c.group_code, c.group_name, c.sort_no, p.lv + 1, p.path || '/' || c.group_code
    FROM product_group c
    JOIN tree p ON c.parent_code = p.group_code
)
SEARCH DEPTH FIRST BY sort_no SET ord
SELECT lv, LPAD(' ', (lv - 1) * 2) || group_name AS tree, path
  FROM tree
 ORDER BY ord;
