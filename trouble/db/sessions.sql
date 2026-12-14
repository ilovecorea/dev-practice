-- BANK 사용자 세션이 무엇을 기다리는지 본다. SYSTEM으로 실행한다.
-- docker exec -i trouble-oracle sqlplus -s system/oracle@FREEPDB1 < db/sessions.sql
SET LINESIZE 200 PAGESIZE 100
COLUMN program FORMAT A28
COLUMN event FORMAT A30
COLUMN wait_class FORMAT A12
SELECT sid, status, program,
       CASE WHEN state = 'WAITING' THEN event ELSE 'ON CPU' END AS event,
       blocking_session AS blocker, seconds_in_wait AS wait_s, sql_id, last_call_et
FROM v$session
WHERE username = 'BANK'
ORDER BY sid;
EXIT
