-- ORCLPDB1에 2MB짜리 언두 테이블스페이스를 만들고, 이 PDB가 쓰게 한다(ORA-01555 재현용).
set linesize 200 pagesize 100
alter session set container = ORCLPDB1;
create undo tablespace undo_small datafile '/opt/oracle/oradata/ORCLCDB/ORCLPDB1/undo_small01.dbf' size 2m autoextend off;
alter system set undo_tablespace = undo_small;
col name for a20
col value for a12
select name, value from v$parameter where name in ('undo_tablespace', 'undo_retention', 'undo_management');
