UPDATE product_group SET parent_code = 'SAVING' WHERE group_code = 'DEP';
WITH tree (group_code, lv) AS (
  SELECT group_code, 1 FROM product_group WHERE group_code = 'DEP'
  UNION ALL
  SELECT c.group_code, p.lv + 1
    FROM product_group c JOIN tree p ON c.parent_code = p.group_code
)
CYCLE group_code SET is_cycle TO 'Y' DEFAULT 'N'
SELECT lv, group_code, is_cycle FROM tree;
ROLLBACK;
