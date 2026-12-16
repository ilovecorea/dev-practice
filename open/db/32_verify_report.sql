-- 검증 결과를 종류별로 모아, 데이터 전환 결과 보고서에 옮길 표를 만든다. TOBE로 접속해 실행한다.
DEFINE run = 'RUN2'
SET VERIFY OFF LINESIZE 100 PAGESIZE 100 TAB OFF
COLUMN check_type FORMAT A10
COLUMN checks     FORMAT 999
COLUMN pass       FORMAT 999
COLUMN fail       FORMAT 999
COLUMN last_check FORMAT A19
SELECT check_type, COUNT(*) checks,
       COUNT(CASE WHEN result = 'PASS' THEN 1 END) pass,
       COUNT(CASE WHEN result = 'FAIL' THEN 1 END) fail,
       TO_CHAR(MAX(checked_at), 'YYYY-MM-DD HH24:MI:SS') last_check
  FROM verify_result WHERE run_tag = '&run'
 GROUP BY ROLLUP (check_type)
 ORDER BY check_type NULLS LAST;
