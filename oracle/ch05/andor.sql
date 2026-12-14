SELECT account_no, product_code, status FROM account
 WHERE product_code = 'SAVING' OR product_code = 'TERM' AND status = 'ACTIVE';
SELECT account_no, product_code, status FROM account
 WHERE (product_code = 'SAVING' OR product_code = 'TERM') AND status = 'ACTIVE';
