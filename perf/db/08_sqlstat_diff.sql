-- 7편: 08_sqlstat_snap.sql 이후 늘어난 SQL별 실행 횟수와 1회당 시간, 블록 수, 행 수를 출력한다. PERF로 접속해 실행한다.
-- 실행 횟수가 100번 이상인 SQL만, DB 시간 합계가 큰 순서로 보여 준다.
SET LINESIZE 200 PAGESIZE 100 FEEDBACK OFF
COLUMN sql_text FORMAT A48
COLUMN execs FORMAT 999,999,999
WITH d AS (
  -- 지금 있는 커서마다 저장해 둔 값을 빼고(새로 생기거나 다시 적재된 커서는 0을 빼고), SQL별로 더한다.
  SELECT n.sql_id, MAX(SUBSTR(n.sql_text, 1, 48)) sql_text,
         SUM(n.executions - NVL(s.execs, 0)) execs, SUM(n.elapsed_time - NVL(s.ela_us, 0)) ela_us,
         SUM(n.cpu_time - NVL(s.cpu_us, 0)) cpu_us, SUM(n.buffer_gets - NVL(s.gets, 0)) gets,
         SUM(n.disk_reads - NVL(s.reads, 0)) reads, SUM(n.rows_processed - NVL(s.rws, 0)) rws,
         SUM(n.parse_calls - NVL(s.parses, 0)) parses
  FROM v$sql n LEFT JOIN sqlstat_snap s ON s.sql_id = n.sql_id AND s.child_address = n.child_address
                                    AND s.loads = n.loads
  WHERE n.parsing_schema_name = 'PERF'
  GROUP BY n.sql_id)
SELECT sql_text, execs,
       ROUND(ela_us / 1e6, 1) AS ela_s,
       ROUND(ela_us / execs) AS ela_us_per,
       ROUND(cpu_us / execs) AS cpu_us_per,
       ROUND(gets / execs, 1) AS gets_per,
       ROUND(reads / execs, 1) AS reads_per,
       ROUND(rws / execs, 1) AS rows_per,
       ROUND(parses / execs, 2) AS parse_per
FROM d WHERE execs >= 100 ORDER BY ela_us DESC FETCH FIRST 10 ROWS ONLY;
