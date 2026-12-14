INSERT INTO account VALUES ('110-01-000001', 100000);
COMMIT;
SELECT tablespace_name, bytes, max_bytes FROM user_ts_quotas;
SELECT privilege FROM user_sys_privs ORDER BY 1;
