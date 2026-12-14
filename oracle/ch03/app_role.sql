SELECT role FROM session_roles;
SELECT role, owner, table_name, privilege FROM role_tab_privs ORDER BY privilege;
ALTER SESSION SET CURRENT_SCHEMA = bank;
SELECT account_no, balance FROM account;
