UPDATE account
   SET interest_rate = CASE product_code WHEN 'SAVING' THEN 2.3 WHEN 'TERM' THEN 3.3 END
 WHERE status = 'ACTIVE';
ROLLBACK;
