-- 결합 인덱스의 첫 번째 열(계좌 번호) 조건 없이, 거래 시각만으로 하루치 거래를 조회한다.
set linesize 200 pagesize 100 feedback off
set autotrace traceonly explain statistics
select count(*), sum(amount) from txn
 where txn_at >= timestamp '2026-03-02 00:00:00' and txn_at < timestamp '2026-03-03 00:00:00';
select /*+ index_ss(txn txn_acct_at_ix) */ count(*), sum(amount) from txn
 where txn_at >= timestamp '2026-03-02 00:00:00' and txn_at < timestamp '2026-03-03 00:00:00';
set autotrace off
