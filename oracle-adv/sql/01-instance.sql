set linesize 200 pagesize 100
col instance_name for a10
col host_name for a14
col version_full for a12
col status for a8
col name for a8
col log_mode for a12
col open_mode for a12
select instance_name, host_name, version_full, status from v$instance;
select name, log_mode, open_mode, cdb from v$database;
