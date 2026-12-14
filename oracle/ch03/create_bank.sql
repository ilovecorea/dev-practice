CREATE USER bank IDENTIFIED BY "Bank_123";
SELECT username, account_status, default_tablespace, expiry_date
  FROM dba_users WHERE username = 'BANK';
