UPDATE account a
   SET a.interest_rate = r.new_rate
  FROM (VALUES ('SAVING', 2.3), ('TERM', 3.3)) r (product_code, new_rate)
 WHERE a.product_code = r.product_code
   AND a.status = 'ACTIVE';
ROLLBACK;
DELETE FROM daily_balance d
  FROM account a
 WHERE a.account_no = d.account_no
   AND a.status = 'DORMANT';
ROLLBACK;
