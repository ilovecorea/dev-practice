-- 7편: 값만 다르고 모양이 같은 SQL(리터럴 SQL)이 공유 풀에 몇 개씩 있는지 센다. PERF로 접속해 실행한다.
-- FORCE_MATCHING_SIGNATURE는 CURSOR_SHARING=FORCE일 때 쓰는 서명이다. 리터럴을 바인드 변수로 바꿔 계산하므로 값만 다른 SQL끼리 같다.
SET LINESIZE 200 PAGESIZE 100 FEEDBACK OFF
COLUMN force_matching_signature FORMAT 99999999999999999999
COLUMN sample_sql FORMAT A70
SELECT force_matching_signature, COUNT(*) AS cursors, ROUND(SUM(sharable_mem) / 1024 / 1024, 1) AS mem_mb,
       MAX(SUBSTR(sql_text, 1, 70)) AS sample_sql
FROM v$sql
WHERE parsing_schema_name = 'PERF' AND force_matching_signature <> 0
GROUP BY force_matching_signature
HAVING COUNT(*) >= 10
ORDER BY cursors DESC;
