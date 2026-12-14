-- 계좌 110-000001의 2026년 3월 거래를 조회하고, 실행 계획과 읽은 블록 수를 본다.
set linesize 200 pagesize 100 feedback off
set autotrace traceonly explain statistics
select txn_id, txn_at, amount from txn
 where account_no = '110-000001'
   and txn_at >= timestamp '2026-03-01 00:00:00' and txn_at < timestamp '2026-04-01 00:00:00';
set autotrace off
