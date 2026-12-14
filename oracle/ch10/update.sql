UPDATE account
   SET interest_rate = CASE product_code WHEN 'SAVING' THEN 2.3 WHEN 'TERM' THEN 3.3 END
 WHERE product_code IN ('SAVING', 'TERM')
   AND status = 'ACTIVE';
SELECT account_no, product_code, status, interest_rate FROM account ORDER BY account_no;
ROLLBACK;
