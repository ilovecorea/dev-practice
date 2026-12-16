-- 이전 시스템의 업무 테이블을 읽기 전용으로 바꿔 데이터를 동결한다. ASIS로 접속해 실행한다.
SET TIMING ON
ALTER TABLE cust_mst READ ONLY;
ALTER TABLE acct_mst READ ONLY;
ALTER TABLE trx_hist READ ONLY;
SET TIMING OFF
COLUMN table_name FORMAT A10
SELECT table_name, read_only FROM user_tables
 WHERE table_name IN ('CUST_MST', 'ACCT_MST', 'TRX_HIST') ORDER BY table_name;
