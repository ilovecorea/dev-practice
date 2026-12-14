-- AWR에 저장된 ASH 표본(DBA_HIST_ACTIVE_SESS_HISTORY)을 스냅샷 14번에 저장된 것만 SQL_ID별로 센다(SYS로 실행).
alter session set container = FREEPDB1;
set linesize 200 pagesize 100
select sql_id, count(*) samples,
       to_char(min(sample_time), 'HH24:MI:SS') first_sample,
       to_char(max(sample_time), 'HH24:MI:SS') last_sample
from dba_hist_active_sess_history
where snap_id = 14
  and user_id = (select user_id from dba_users where username = 'BANK')
group by sql_id
order by samples desc
fetch first 3 rows only;
-- 표본 한 개가 나타내는 시간(마이크로초)을 메모리의 ASH와 AWR에 저장된 ASH에서 비교한다.
select 'V$ASH' src, min(usecs_per_row) min_usecs, max(usecs_per_row) max_usecs
from v$active_session_history where sql_id = 'gxq6kxj8q3nhw'
union all
select 'AWR', min(usecs_per_row), max(usecs_per_row)
from dba_hist_active_sess_history where sql_id = 'gxq6kxj8q3nhw';
