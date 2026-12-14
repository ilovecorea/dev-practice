SELECT balance FROM account WHERE account_no = '110-01-000010';
SELECT txn_id, txn_type, amount, balance_after FROM txn WHERE account_no = '110-01-000010' ORDER BY txn_id;
