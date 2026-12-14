-- AWR에 저장된 느린 SQL의 실행 계획을 본다(SYS로 실행). SQL_ID는 08-top-sql.sql 출력에 맞춰 바꾼다.
alter session set container = FREEPDB1;
set linesize 200 pagesize 0
select * from table(dbms_xplan.display_workload_repository(
  sql_id => 'gxq6kxj8q3nhw', format => 'TYPICAL', awr_location => 'AWR_PDB'));
