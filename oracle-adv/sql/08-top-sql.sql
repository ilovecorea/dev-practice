-- 공유 풀의 SQL 가운데 실행 시간 합계가 큰 순서로 다섯 개를 본다(SYS로 실행).
alter session set container = ORCLPDB1;
set linesize 200 pagesize 100
col sql_text format a45
select sql_id, executions execs,
       round(elapsed_time / 1e6, 2) elapsed_s,
       round(elapsed_time / greatest(executions, 1) / 1e3, 2) ms_per_exec,
       buffer_gets,
       round(buffer_gets / greatest(executions, 1)) gets_per_exec,
       substr(sql_text, 1, 45) sql_text
from v$sql
where parsing_schema_name = 'BANK'
order by elapsed_time desc
fetch first 5 rows only;
