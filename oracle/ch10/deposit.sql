UPDATE account SET balance = balance + 300000 WHERE account_no = '110-01-000010';
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo)
SELECT account_no, 'DEPOSIT', 300000, balance, TIMESTAMP '2026-12-10 10:00:00', '첫 입금'
  FROM account WHERE account_no = '110-01-000010';
COMMIT;
SELECT a.balance, t.txn_id, t.amount, t.balance_after
  FROM account a JOIN txn t ON t.account_no = a.account_no
 WHERE a.account_no = '110-01-000010';
