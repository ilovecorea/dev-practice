-- 최근 10분 동안 ASH 표본을 SQL_ID와 대기 이벤트별로 세어, 활성 세션이 어느 SQL에서 시간을 썼는지 본다(SYS로 실행).
alter session set container = ORCLPDB1;
set linesize 200 pagesize 100
col event format a30
select sql_id, session_state, nvl(event, 'ON CPU') event, count(*) samples
from v$active_session_history
where sample_time > systimestamp - interval '10' minute
  and user_id = (select user_id from dba_users where username = 'BANK')
group by sql_id, session_state, nvl(event, 'ON CPU')
order by samples desc
fetch first 5 rows only;
