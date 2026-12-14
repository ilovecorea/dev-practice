-- 실습하려고 데이터베이스의 FORCE LOGGING을 잠시 끈다(SYS로 실행). 확인한 뒤 09-force-on.sql로 되돌린다.
alter database no force logging;
select force_logging from v$database;
