-- tx_history를 읽는 SQL의 실행 통계를 본다. SYSTEM으로 실행한다.
SET LINESIZE 200 PAGESIZE 100
COLUMN sql_text FORMAT A60
SELECT sql_id, executions AS execs,
       ROUND(elapsed_time / NULLIF(executions, 0) / 1000) AS avg_ms,
       ROUND(cpu_time / NULLIF(executions, 0) / 1000) AS cpu_ms,
       ROUND(buffer_gets / NULLIF(executions, 0)) AS gets_per_exec,
       SUBSTR(sql_text, 1, 60) AS sql_text
FROM v$sql
WHERE parsing_schema_name = 'BANK' AND sql_text LIKE '%tx_history%' AND sql_text NOT LIKE '%v$sql%'
ORDER BY elapsed_time DESC;
EXIT
