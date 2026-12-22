-- AWR에 저장된 ASH 표본(DBA_HIST_ACTIVE_SESS_HISTORY) 가운데 PDB의 스냅샷 5번에 저장된 것만 SQL_ID별로 센다(SYS로 실행).
-- 19c의 PDB에서는 이 뷰에 CDB 루트의 AWR 표본도 함께 나오므로, dbid를 PDB의 DBID(con_dbid)로 제한한다.
alter session set container = ORCLPDB1;
set linesize 200 pagesize 100
select sql_id, count(*) samples,
       to_char(min(sample_time), 'HH24:MI:SS') first_sample,
       to_char(max(sample_time), 'HH24:MI:SS') last_sample
from dba_hist_active_sess_history
where dbid = (select con_dbid from v$database)
  and snap_id = 5
  and user_id = (select user_id from dba_users where username = 'BANK')
group by sql_id
order by samples desc
fetch first 3 rows only;
-- 표본 한 개가 나타내는 시간(마이크로초)을 메모리의 ASH와 AWR에 저장된 ASH에서 비교한다.
select 'V$ASH' src, min(usecs_per_row) min_usecs, max(usecs_per_row) max_usecs
from v$active_session_history where sql_id = 'gxq6kxj8q3nhw'
union all
select 'AWR', min(usecs_per_row), max(usecs_per_row)
from dba_hist_active_sess_history
where dbid = (select con_dbid from v$database) and sql_id = 'gxq6kxj8q3nhw';
