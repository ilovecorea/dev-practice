SELECT account_no, txn_at, txn_type, amount, balance_after
  FROM (SELECT t.*, ROW_NUMBER() OVER (PARTITION BY account_no ORDER BY txn_at DESC, txn_id DESC) AS rn
          FROM txn t)
 WHERE rn = 1
 ORDER BY account_no;
SELECT account_no, txn_id, amount, rn
  FROM (SELECT account_no, txn_id, amount,
               ROW_NUMBER() OVER (PARTITION BY account_no ORDER BY amount DESC, txn_id) AS rn
          FROM txn
         WHERE txn_type = 'DEPOSIT')
 WHERE rn <= 2
 ORDER BY account_no, rn;
