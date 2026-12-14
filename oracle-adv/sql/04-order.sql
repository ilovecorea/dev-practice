-- 같은 조회를 (계좌 번호, 거래 시각) 인덱스와 (거래 시각, 계좌 번호) 인덱스로 각각 실행해 읽은 블록 수를 비교한다.
set linesize 200 pagesize 100 feedback off
set autotrace traceonly explain statistics
select /*+ index(txn txn_acct_at_ix) */ txn_id, txn_at, amount from txn
 where account_no = '110-000001'
   and txn_at >= timestamp '2026-03-01 00:00:00' and txn_at < timestamp '2026-04-01 00:00:00';
select /*+ index(txn txn_at_acct_ix) */ txn_id, txn_at, amount from txn
 where account_no = '110-000001'
   and txn_at >= timestamp '2026-03-01 00:00:00' and txn_at < timestamp '2026-04-01 00:00:00';
set autotrace off
