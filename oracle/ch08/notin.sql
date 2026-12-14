SELECT txn_id, memo FROM txn WHERE account_no = '110-01-000002' ORDER BY txn_id;
SELECT txn_id, memo FROM txn
 WHERE account_no = '110-01-000001'
   AND memo NOT IN (SELECT memo FROM txn WHERE account_no = '110-01-000002')
 ORDER BY txn_id;
SELECT t.txn_id, t.memo FROM txn t
 WHERE t.account_no = '110-01-000001'
   AND NOT EXISTS (SELECT 1 FROM txn x WHERE x.account_no = '110-01-000002' AND x.memo = t.memo)
 ORDER BY t.txn_id;
SELECT txn_id, memo FROM txn
 WHERE account_no = '110-01-000001'
   AND memo NOT IN (SELECT memo FROM txn WHERE account_no = '110-01-000002' AND memo IS NOT NULL)
 ORDER BY txn_id;
