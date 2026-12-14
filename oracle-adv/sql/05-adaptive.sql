-- 조인 SQL의 적응형 계획(adaptive plan)에서 쓰이지 않은 단계까지 함께 본다.
set linesize 200 pagesize 100 feedback off verify off
col sql_id new_value v1
select sql_id from v$sql where sql_text like 'select /*+ gather_plan_statistics */ /* lab05-join */%';
select * from table(dbms_xplan.display_cursor('&v1', null, 'ALLSTATS LAST +ADAPTIVE'));
