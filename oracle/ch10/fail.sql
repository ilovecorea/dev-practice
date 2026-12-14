UPDATE account SET balance = balance - 50000 WHERE account_no = '110-01-000010';
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo)
VALUES ('110-01-000010', 'WITHDRAW', -50000, 250000, TIMESTAMP '2026-12-10 11:00:00', '출금');
SELECT balance FROM account WHERE account_no = '110-01-000010';
ROLLBACK;
SELECT balance FROM account WHERE account_no = '110-01-000010';
