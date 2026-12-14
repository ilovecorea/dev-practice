-- 같은 SQL을 실행 통계를 모으며 실행하고, 실제로 쓰인 실행 계획과 단계별 실제 행 수를 본다.
set linesize 200 pagesize 100 feedback off verify off
set autotrace traceonly statistics
select /*+ gather_plan_statistics */ /* lab05-join */
       a.account_no, a.product_code, t.txn_id, t.txn_at, t.amount
  from account a join txn t on t.account_no = a.account_no
 where a.customer_id = 1
   and t.txn_at >= timestamp '2026-03-01 00:00:00' and t.txn_at < timestamp '2026-04-01 00:00:00';
set autotrace off
col sql_id new_value v_sql_id
select sql_id, child_number, executions from v$sql
 where sql_text like 'select /*+ gather_plan_statistics */ /* lab05-join */%';
select * from table(dbms_xplan.display_cursor('&v_sql_id', null, 'ALLSTATS LAST'));
