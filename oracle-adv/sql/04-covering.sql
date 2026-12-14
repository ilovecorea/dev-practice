-- 조회하는 열이 모두 인덱스에 있으면 테이블을 읽지 않는다. 열 하나를 더하면 테이블을 읽는다.
set linesize 200 pagesize 100 feedback off
set autotrace traceonly explain statistics
select txn_at from txn where account_no = '110-000001';
select txn_at, amount from txn where account_no = '110-000001';
set autotrace off
