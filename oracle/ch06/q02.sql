SELECT a.account_no, t.txn_id FROM account a
  LEFT JOIN txn t ON t.account_no = a.account_no AND t.txn_at >= TIMESTAMP '2026-12-01 00:00:00' AND a.status <> 'CLOSED'
 ORDER BY a.account_no, t.txn_id;
