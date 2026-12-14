-- 데이터베이스를 내렸다가 NOMOUNT, MOUNT, OPEN 단계를 하나씩 올린다.
set linesize 200 pagesize 100
col status for a10
col name for a10
col open_mode for a12
shutdown immediate
startup nomount
select status from v$instance;
select name from v$database;
alter database mount;
select status from v$instance;
select name, open_mode from v$database;
alter database open;
select status from v$instance;
select name, open_mode from v$database;
show pdbs
