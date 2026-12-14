INSERT INTO txn (account_no, txn_type, amount, balance_after, memo)
  VALUES ('110-01-000001', 'DEPOSIT', 100000, 600000, '급여 입금');
UPDATE account SET balance = 600000 WHERE account_no = '110-01-000001';
COMMIT;
SELECT txn_id, account_no, txn_type, amount, balance_after, memo FROM txn;
DELETE FROM account WHERE account_no = '110-01-000001';
