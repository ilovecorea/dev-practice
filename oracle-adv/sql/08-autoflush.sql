-- PDB의 자동 AWR 스냅샷 설정과, 자동(snap_flag 0)과 수동(snap_flag 1)으로 만든 스냅샷 개수를 본다(SYS로 실행).
alter session set container = ORCLPDB1;
show parameter awr_pdb_autoflush_enabled
select snap_flag, count(*) from awr_pdb_snapshot group by snap_flag order by snap_flag;
