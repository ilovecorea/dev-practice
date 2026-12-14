UPDATE account SET balance = balance + 10000 WHERE account_no = '110-01-000010';
SAVEPOINT after_first;
UPDATE account SET balance = balance + 20000 WHERE account_no = '110-01-000010';
SELECT balance FROM account WHERE account_no = '110-01-000010';
ROLLBACK TO SAVEPOINT after_first;
SELECT balance FROM account WHERE account_no = '110-01-000010';
ROLLBACK;
SELECT balance FROM account WHERE account_no = '110-01-000010';
