MERGE INTO daily_balance d
USING (SELECT DATE '2026-12-10' AS base_date, account_no, balance
         FROM account
        WHERE status <> 'CLOSED') s
   ON (d.base_date = s.base_date AND d.account_no = s.account_no)
 WHEN MATCHED THEN
   UPDATE SET d.balance = s.balance
 WHEN NOT MATCHED THEN
   INSERT (base_date, account_no, balance) VALUES (s.base_date, s.account_no, s.balance);
COMMIT;
SELECT base_date, account_no, balance FROM daily_balance ORDER BY account_no;
