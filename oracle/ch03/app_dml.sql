SELECT * FROM bank.account;
UPDATE bank.account SET balance = balance + 1000 WHERE account_no = '110-01-000001';
ROLLBACK;
DELETE FROM bank.account;
SELECT owner, table_name, privilege FROM user_tab_privs ORDER BY privilege;
