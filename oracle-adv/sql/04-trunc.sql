-- 하루치 거래를 TRUNC 조건과 범위 조건으로 각각 조회해 실행 계획과 읽은 블록 수를 비교한다.
set linesize 200 pagesize 100 feedback off
set autotrace traceonly explain statistics
select count(*), sum(amount) from txn where trunc(txn_at) = date '2026-03-02';
select count(*), sum(amount) from txn
 where txn_at >= timestamp '2026-03-02 00:00:00' and txn_at < timestamp '2026-03-03 00:00:00';
set autotrace off
