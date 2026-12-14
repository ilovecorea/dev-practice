-- 함수 기반 인덱스를 만든 뒤 TRUNC 조건의 실행 계획과 읽은 블록 수를 다시 본다.
set linesize 200 pagesize 100 feedback off
set autotrace traceonly explain statistics
select count(*), sum(amount) from txn where trunc(txn_at) = date '2026-03-02';
set autotrace off
