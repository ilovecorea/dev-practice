-- WAS별 DB 세션 수와 DB의 최대 세션 설정을 확인한다
set pagesize 100 linesize 120 feedback off
column machine format a12
select machine, status, count(*) cnt from v$session where username = 'INFRA' group by machine, status order by machine, status;
column name format a10
column value format a10
select name, value from v$parameter where name in ('processes', 'sessions');
