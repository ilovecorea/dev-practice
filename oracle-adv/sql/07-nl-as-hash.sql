-- 앞의 고객 1~5번 조회를 힌트로 해시 조인으로 실행해, 읽은 블록 수를 비교한다.
set linesize 200 pagesize 100 feedback off verify off
set autotrace traceonly statistics
select /*+ gather_plan_statistics leading(a t) use_hash(t) */ /* lab07-nl-hash */ a.account_no, t.txn_id, t.amount
  from account a join txn t on t.account_no = a.account_no
 where a.customer_id between 1 and 5
   and t.txn_at >= timestamp '2026-03-01 00:00:00' and t.txn_at < timestamp '2026-04-01 00:00:00';
set autotrace off
col sql_id new_value v1
select sql_id from v$sql where sql_text like '%/* lab07-nl-hash */%' and sql_text not like '%v$sql%' and rownum = 1;
select * from table(dbms_xplan.display_cursor('&v1', null, 'ALLSTATS LAST'));
