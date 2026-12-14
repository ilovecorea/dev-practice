SELECT a.account_no, t.txn_id FROM account a, txn t
 WHERE t.account_no(+) = a.account_no AND (t.txn_type(+) = 'WITHDRAW' OR t.amount(+) > 5000000)
 ORDER BY a.account_no, t.txn_id;
SELECT a.account_no, t.txn_id FROM account a, txn t
 WHERE t.account_no(+) = a.account_no AND t.txn_type(+) IN ('WITHDRAW')
 ORDER BY a.account_no, t.txn_id;
