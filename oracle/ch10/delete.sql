DELETE FROM daily_balance
 WHERE account_no IN (SELECT account_no FROM account WHERE status = 'DORMANT');
SELECT COUNT(*) AS cnt FROM daily_balance;
ROLLBACK;
SELECT COUNT(*) AS cnt FROM daily_balance;
