-- 아카이브 로그 파일의 위치를 정하는 파라미터를 확인한다.
col name for a28
col value for a20
select name, value from v$parameter
 where name in ('log_archive_dest', 'log_archive_dest_1', 'db_recovery_file_dest', 'db_recovery_file_dest_size', 'log_archive_format')
 order by name;
