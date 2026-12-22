-- 실습하려고 데이터베이스의 FORCE LOGGING을 잠시 켠다(SYS로 실행). 확인한 뒤 09-no-force.sql로 되돌린다.
alter database force logging;
select force_logging from v$database;
