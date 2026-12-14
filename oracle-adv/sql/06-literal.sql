-- 지점(BRANCH) 거래를 리터럴 조건으로 집계하고, 추정 행 수와 실제 행 수를 비교한다.
set linesize 200 pagesize 100 feedback off verify off
set autotrace traceonly statistics
select /*+ gather_plan_statistics */ /* lab06-branch */ count(*), sum(amount)
  from txn_ch where channel = 'BRANCH';
set autotrace off
col sql_id new_value v1
select sql_id from v$sql where sql_text like 'select /*+ gather_plan_statistics */ /* lab06-branch */%' and rownum = 1;
select * from table(dbms_xplan.display_cursor('&v1', null, 'ALLSTATS LAST'));
