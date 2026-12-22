-- PDB에서 AWR 스냅샷을 하나 만들고, 최근 스냅샷 번호와 시각을 본다(SYS로 실행).
alter session set container = ORCLPDB1;
set serveroutput on
exec dbms_output.put_line('snap_id = ' || dbms_workload_repository.create_snapshot)
select snap_id, to_char(begin_interval_time, 'YYYY-MM-DD HH24:MI:SS') begin_time,
       to_char(end_interval_time, 'YYYY-MM-DD HH24:MI:SS') end_time
from awr_pdb_snapshot
order by snap_id desc
fetch first 2 rows only;
