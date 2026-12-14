-- 모든 계좌의 2026년 3월 거래를 상품 종류별로 집계하고, 옵티마이저가 고른 조인 방식과 단계별 실행 통계를 본다.
set linesize 200 pagesize 100 feedback off verify off
set autotrace traceonly statistics
select /*+ gather_plan_statistics */ /* lab07-hash */ a.product_code, count(*), sum(t.amount)
  from account a join txn t on t.account_no = a.account_no
 where t.txn_at >= timestamp '2026-03-01 00:00:00' and t.txn_at < timestamp '2026-04-01 00:00:00'
 group by a.product_code;
set autotrace off
col sql_id new_value v1
select sql_id from v$sql where sql_text like '%/* lab07-hash */%' and sql_text not like '%v$sql%' and rownum = 1;
select * from table(dbms_xplan.display_cursor('&v1', null, 'ALLSTATS LAST'));
