SELECT COUNT(*) AS acct_cnt FROM bank.account;
SELECT * FROM bank.txn;
SELECT owner, table_name, privilege FROM user_tab_privs WHERE owner = 'BANK';
UPDATE bank.account SET balance = 0;
