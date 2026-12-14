SELECT a.account_no, t.txn_id, TO_CHAR(t.txn_at, 'MM-DD HH24:MI') AS txn_at
  FROM account a
  LEFT JOIN txn t ON t.account_no = a.account_no AND t.txn_at >= TIMESTAMP '2026-12-01 00:00:00'
 WHERE a.status <> 'CLOSED'
 ORDER BY a.account_no, t.txn_id;
SELECT a.account_no, t.txn_id, TO_CHAR(t.txn_at, 'MM-DD HH24:MI') AS txn_at
  FROM account a
  LEFT JOIN txn t ON t.account_no = a.account_no
 WHERE t.txn_at >= TIMESTAMP '2026-12-01 00:00:00' AND a.status <> 'CLOSED'
 ORDER BY a.account_no, t.txn_id;
