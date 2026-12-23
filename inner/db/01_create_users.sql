-- 실습 사용자를 만든다. sysdba 로 CDB 에 접속해 실행한다.
-- core: 계정계 원장, info: 정보계, replica: 조회 전용 DB 역할, c##cdc: 로그 기반 변경 데이터 캡처(7편)
alter session set container = ORCLPDB1;

create user core identified by core123 quota unlimited on users;
grant create session, create table, create sequence, create view, create procedure to core;

create user info identified by info123 quota unlimited on users;
grant create session, create table, create sequence, create view, create procedure to info;

create user replica identified by replica123 quota unlimited on users;
grant create session, create table, create materialized view, create job to replica;

alter session set container = CDB$ROOT;

-- LogMiner 로 리두 로그를 읽는 공통 사용자. 7편에서만 쓴다.
create user c##cdc identified by cdc123 container = all;
grant create session, set container, logmining to c##cdc container = all;
grant select on v_$database to c##cdc container = all;
grant select on v_$log to c##cdc container = all;
grant select on v_$logfile to c##cdc container = all;
grant select on v_$archived_log to c##cdc container = all;
grant select on v_$logmnr_contents to c##cdc container = all;
grant execute on dbms_logmnr to c##cdc container = all;
grant select_catalog_role to c##cdc container = all;
grant select any transaction to c##cdc container = all;
grant select on v_$transaction to c##cdc container = all;
-- 공통 사용자가 CDB 에서 V$ 뷰를 조회할 때 모든 PDB 의 행이 보이게 한다. 없으면 PDB 의 진행 중인 트랜잭션이 안 보인다.
alter user c##cdc set container_data = all container = current;

-- 리두 로그에 행을 찾는 데 필요한 정보(최소 정보와 기본 키 값)를 더 기록한다. 7편에서 쓴다.
alter database add supplemental log data;
alter database add supplemental log data (primary key) columns;
