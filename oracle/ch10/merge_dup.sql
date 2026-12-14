MERGE INTO daily_balance d
USING (SELECT DATE '2026-12-10' AS base_date, account_no, balance_after AS balance
         FROM txn
        WHERE txn_at < DATE '2026-12-11') s
   ON (d.base_date = s.base_date AND d.account_no = s.account_no)
 WHEN MATCHED THEN
   UPDATE SET d.balance = s.balance;
ROLLBACK;
