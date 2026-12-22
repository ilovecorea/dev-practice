-- 09-force-on.sql로 켠 FORCE LOGGING을 다시 끈다(SYS로 실행).
alter database no force logging;
select force_logging from v$database;
