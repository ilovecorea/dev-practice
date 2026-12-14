UPDATE account SET balance = balance + 100000 WHERE account_no = '110-01-000010';
INSERT INTO txn (account_no, txn_type, amount, balance_after, txn_at, memo)
SELECT account_no, 'DEPOSIT', 100000, balance, TIMESTAMP '2026-12-10 15:00:00', '추가 입금'
  FROM account WHERE account_no = '110-01-000010';
COMMIT;
