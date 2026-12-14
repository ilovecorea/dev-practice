-- 2026년 3월 거래를 TO_CHAR 조건과 범위 조건으로 각각 집계해, 추정 행 수(E-Rows)와 실제 행 수(A-Rows)를 비교한다.
set linesize 200 pagesize 100 feedback off verify off
set autotrace traceonly statistics
select /*+ gather_plan_statistics */ /* lab05-tochar */ a.product_code, count(*), sum(t.amount)
  from account a join txn t on t.account_no = a.account_no
 where to_char(t.txn_at, 'YYYYMM') = '202603'
 group by a.product_code;
select /*+ gather_plan_statistics */ /* lab05-range */ a.product_code, count(*), sum(t.amount)
  from account a join txn t on t.account_no = a.account_no
 where t.txn_at >= timestamp '2026-03-01 00:00:00' and t.txn_at < timestamp '2026-04-01 00:00:00'
 group by a.product_code;
set autotrace off
col sql_id new_value v1
select sql_id from v$sql where sql_text like 'select /*+ gather_plan_statistics */ /* lab05-tochar */%';
select * from table(dbms_xplan.display_cursor('&v1', null, 'ALLSTATS LAST'));
col sql_id new_value v2
select sql_id from v$sql where sql_text like 'select /*+ gather_plan_statistics */ /* lab05-range */%';
select * from table(dbms_xplan.display_cursor('&v2', null, 'ALLSTATS LAST'));
