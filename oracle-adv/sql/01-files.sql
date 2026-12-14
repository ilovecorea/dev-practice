set linesize 200 pagesize 100
col name for a60
col member for a50
col tablespace_name for a10
col file_name for a60
select name from v$controlfile;
select group#, member from v$logfile order by group#;
select group#, round(bytes/1024/1024) mb, members, status from v$log order by group#;
select con_id, name, open_mode from v$pdbs;
select con_id, tablespace_name, file_name, round(bytes/1024/1024) mb from cdb_data_files order by con_id, file_id;
select con_id, tablespace_name, file_name, round(bytes/1024/1024) mb from cdb_temp_files order by con_id;
