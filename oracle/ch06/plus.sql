SELECT a.account_no, t.txn_id FROM account a, txn t
 WHERE t.account_no(+) = a.account_no AND t.txn_at(+) >= TIMESTAMP '2026-12-01 00:00:00' AND a.status <> 'CLOSED'
 ORDER BY a.account_no, t.txn_id;
SELECT a.account_no, t.txn_id FROM account a, txn t
 WHERE t.account_no(+) = a.account_no AND t.txn_at >= TIMESTAMP '2026-12-01 00:00:00' AND a.status <> 'CLOSED'
 ORDER BY a.account_no, t.txn_id;
