-- 26ai 전용. 우선순위 대기 시간 설정을 지우고 PDB를 다시 열어, 대기 이벤트 이름까지 실습 전 상태로 되돌린다.
alter session set container = ORCLPDB1;
alter system reset priority_txns_high_wait_target;
alter session set container = CDB$ROOT;
alter pluggable database orclpdb1 close immediate;
alter pluggable database orclpdb1 open;
alter session set container = ORCLPDB1;
col name for a32
col value for a12
select name, value, isdefault, ismodified from v$parameter where name like 'priority_txns%wait_target';
