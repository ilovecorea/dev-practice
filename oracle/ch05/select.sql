SELECT account_no, product_code AS product, balance, balance * interest_rate / 100 AS yearly_interest
  FROM account WHERE status = 'ACTIVE';
SELECT DISTINCT product_code FROM account;
