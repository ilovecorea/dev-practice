-- 되돌리기: 이전 시스템의 업무 테이블을 다시 쓸 수 있게 바꾼다. ASIS로 접속해 실행한다.
SET TIMING ON
ALTER TABLE cust_mst READ WRITE;
ALTER TABLE acct_mst READ WRITE;
ALTER TABLE trx_hist READ WRITE;
SET TIMING OFF
COLUMN table_name FORMAT A10
SELECT table_name, read_only FROM user_tables
 WHERE table_name IN ('CUST_MST', 'ACCT_MST', 'TRX_HIST') ORDER BY table_name;
