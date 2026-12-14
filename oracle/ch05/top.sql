SELECT account_no, balance FROM account WHERE ROWNUM <= 3 ORDER BY balance DESC;
SELECT account_no, balance FROM (SELECT account_no, balance FROM account ORDER BY balance DESC) WHERE ROWNUM <= 3;
SELECT account_no, balance FROM account ORDER BY balance DESC FETCH FIRST 3 ROWS ONLY;
SELECT account_no, balance FROM account ORDER BY balance DESC OFFSET 3 ROWS FETCH NEXT 2 ROWS ONLY;
