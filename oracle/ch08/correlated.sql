SELECT t.account_no, t.txn_at, t.txn_type, t.amount, t.balance_after
  FROM txn t
 WHERE t.txn_at = (SELECT MAX(x.txn_at) FROM txn x WHERE x.account_no = t.account_no)
 ORDER BY t.account_no;
SELECT a.account_no, a.balance, t.balance_after
  FROM account a JOIN txn t ON t.account_no = a.account_no
 WHERE t.txn_at = (SELECT MAX(x.txn_at) FROM txn x WHERE x.account_no = a.account_no)
   AND a.balance <> t.balance_after;
