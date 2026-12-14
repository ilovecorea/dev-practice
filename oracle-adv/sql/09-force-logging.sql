-- 데이터베이스의 아카이브 로그 모드와 FORCE LOGGING 설정을 본다(SYS로 실행).
select log_mode, force_logging from v$database;
alter session set container = FREEPDB1;
select pdb_name, force_logging from dba_pdbs;
