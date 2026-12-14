-- 다른 세션을 막고 있는 세션과, 그 세션이 마지막으로 실행한 SQL을 본다. SYSTEM으로 실행한다.
SET LINESIZE 200 PAGESIZE 100
COLUMN program FORMAT A30
COLUMN machine FORMAT A14
COLUMN last_sql FORMAT A70
SELECT s.sid, s.serial#, s.status, s.program, s.machine, s.last_call_et AS idle_s,
       q.sql_text AS last_sql
FROM v$session s
LEFT JOIN v$sql q ON q.sql_id = s.prev_sql_id AND q.child_number = s.prev_child_number
WHERE s.sid IN (SELECT blocking_session FROM v$session WHERE blocking_session IS NOT NULL);
EXIT
