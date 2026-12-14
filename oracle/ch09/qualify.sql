SELECT account_no, txn_at, txn_type, amount
  FROM txn
QUALIFY ROW_NUMBER() OVER (PARTITION BY account_no ORDER BY txn_at DESC, txn_id DESC) = 1
 ORDER BY account_no;
