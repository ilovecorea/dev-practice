SELECT account_no, balance AS bal FROM account WHERE bal >= 1000000;
SELECT account_no, product_code, balance AS bal FROM account WHERE balance >= 1000000 ORDER BY bal DESC;
