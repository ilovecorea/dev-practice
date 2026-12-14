-- 병렬 DML을 켜고 병렬도 4로 다이렉트 패스 INSERT를 실행해, 실행 계획과 실제로 병렬 처리되었는지 본다.
set linesize 150 pagesize 100
col name format a30
col value format a10
select name, value from v$parameter where name in ('cpu_count', 'parallel_max_servers');
truncate table txn_load;
alter session enable parallel dml;
insert /*+ append parallel(txn_load 4) */ into txn_load
select /*+ parallel(txn 4) */ * from txn where txn_id <= 200000;
select * from table(dbms_xplan.display_cursor(format => 'BASIC +PARALLEL +NOTE'));
select statistic, last_query from v$pq_sesstat
where statistic in ('Queries Parallelized', 'DML Parallelized', 'Allocation Height', 'Server Threads');
commit;
