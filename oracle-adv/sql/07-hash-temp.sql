-- 해시 조인에 쓸 메모리를 일부러 작게 정하고, 거래 쪽으로 해시 테이블을 만들어 임시 테이블스페이스를 쓰는지 본다.
set linesize 220 pagesize 100 feedback off verify off
alter session set workarea_size_policy = manual;
alter session set hash_area_size = 131072;
set autotrace traceonly statistics
select /*+ gather_plan_statistics leading(t a) use_hash(a) */ /* lab07-hash-temp */ a.product_code, count(*), sum(t.amount)
  from account a join txn t on t.account_no = a.account_no
 where t.txn_at >= timestamp '2026-03-01 00:00:00' and t.txn_at < timestamp '2026-04-01 00:00:00'
 group by a.product_code;
set autotrace off
col sql_id new_value v1
select sql_id from v$sql where sql_text like '%/* lab07-hash-temp */%' and sql_text not like '%v$sql%' and rownum = 1;
select * from table(dbms_xplan.display_cursor('&v1', null, 'ALLSTATS LAST'));
col operation_type format a16
col last_execution format a14
select operation_type, last_memory_used, last_execution, last_tempseg_size,
       optimal_executions, onepass_executions, multipasses_executions
  from v$sql_workarea where sql_id = '&v1' order by operation_id;
