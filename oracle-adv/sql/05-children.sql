-- TO_CHAR 조건 SQL의 자식 커서마다 실행 횟수와, 다시 최적화할 대상으로 표시되었는지를 본다.
set linesize 200 pagesize 100 feedback off
select sql_id, child_number, plan_hash_value, executions, is_reoptimizable
  from v$sql
 where sql_text like 'select /*+ gather_plan_statistics */ /* lab05-tochar */%'
 order by child_number;
