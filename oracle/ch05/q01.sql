SELECT account_no, NVL(closed_on, '해지 전') AS closed FROM account WHERE customer_id = 3;
