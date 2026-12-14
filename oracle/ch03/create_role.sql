REVOKE SELECT, UPDATE ON bank.account FROM bank_app;
CREATE ROLE bank_app_role;
GRANT SELECT, INSERT, UPDATE ON bank.account TO bank_app_role;
GRANT bank_app_role TO bank_app;
