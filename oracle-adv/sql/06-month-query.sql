-- 2027년 1월 거래를 집계하고, 추정 행 수와 실제 행 수를 비교한다.
set linesize 200 pagesize 100 feedback off verify off
set autotrace traceonly statistics
select /*+ gather_plan_statistics */ /* lab06-month */ count(*), sum(amount)
  from txn_ch
 where txn_at >= timestamp '2027-01-01 00:00:00' and txn_at < timestamp '2027-02-01 00:00:00';
set autotrace off
col sql_id new_value v1
select sql_id from v$sql where sql_text like 'select /*+ gather_plan_statistics */ /* lab06-month */%' and rownum = 1;
select * from table(dbms_xplan.display_cursor('&v1', null, 'ALLSTATS LAST'));
