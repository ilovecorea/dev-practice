-- Data Pump 작업 계정이 받은 역할에 CREATE TABLE 권한이 들어 있는지 본다. sysdba로 실행한다.
alter session set container = FREEPDB1;
col role format a30
col privilege format a20
select role, privilege from role_sys_privs
 where role in ('DATAPUMP_EXP_FULL_DATABASE', 'DATAPUMP_IMP_FULL_DATABASE') and privilege = 'CREATE TABLE';
select granted_role from dba_role_privs where grantee = 'MIG_ADMIN' order by 1;
