-- PDB의 스냅샷 13번과 14번 사이 AWR 보고서를 텍스트로 출력한다(SYS로 실행). 스냅샷 번호는 08-snapshot.sql 출력에 맞춰 바꾼다.
alter session set container = FREEPDB1;
set linesize 200 pagesize 0 heading off feedback off trimspool on
select output
from table(dbms_workload_repository.awr_report_text(
       (select con_dbid from v$database), 1, 13, 14));
