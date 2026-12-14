CREATE PROFILE app_profile LIMIT PASSWORD_LIFE_TIME UNLIMITED FAILED_LOGIN_ATTEMPTS 10;
ALTER USER bank_app PROFILE app_profile;
SELECT username, profile, account_status, expiry_date
  FROM dba_users WHERE username LIKE 'BANK%' ORDER BY 1;
