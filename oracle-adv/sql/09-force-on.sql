-- 09-no-force.sql로 끈 FORCE LOGGING을 다시 켠다(SYS로 실행).
alter database force logging;
select force_logging from v$database;
