-- 병렬 DML을 켜고 병렬도 4로 다이렉트 패스 INSERT를 실행해, 실제로 병렬 처리되었는지와 실행 계획을 본다.
-- 병렬 처리 통계는 INSERT 바로 다음에 조회한다. 다른 문장을 먼저 실행하면 LAST_QUERY 가 그 문장의 값으로 바뀐다.
set linesize 150 pagesize 100 verify off
col name format a30
col value format a10
select name, value from v$parameter where name in ('cpu_count', 'parallel_max_servers');
truncate table txn_load;
alter session enable parallel dml;
insert /*+ append parallel(txn_load 4) */ into txn_load
select /*+ parallel(txn 4) */ * from txn where txn_id <= 200000;
select statistic, last_query from v$pq_sesstat
where statistic in ('Queries Parallelized', 'DML Parallelized', 'Allocation Height', 'Server Threads');
col sql_id new_value ins_sql noprint
col child_number new_value ins_child noprint
select sql_id, child_number from v$sql
where sql_text like 'insert /*+ append parallel(txn_load 4) */%'
order by last_active_time desc fetch first 1 rows only;
select * from table(dbms_xplan.display_cursor('&ins_sql', &ins_child, 'BASIC +PARALLEL +NOTE'));
commit;
