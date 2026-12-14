-- 다이렉트 패스로 넣은 뒤 커밋하기 전에 같은 테이블을 읽으면 어떻게 되는지 본다. 실행 계획으로 다이렉트 패스(LOAD AS SELECT)였는지도 확인한다.
set linesize 120 pagesize 100
truncate table txn_load;
insert /*+ append */ into txn_load select * from txn where txn_id <= 1000;
select * from table(dbms_xplan.display_cursor(format => 'BASIC'));
select count(*) from txn_load;
commit;
select count(*) from txn_load;
