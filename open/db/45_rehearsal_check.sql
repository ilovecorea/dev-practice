-- 회차별 검증 결과를 PASS와 FAIL로 센다. TOBE로 접속해 실행한다.
SET LINESIZE 100 PAGESIZE 100 TAB OFF
COLUMN run_tag FORMAT A6
SELECT run_tag, COUNT(*) checks,
       COUNT(CASE WHEN result = 'PASS' THEN 1 END) pass,
       COUNT(CASE WHEN result = 'FAIL' THEN 1 END) fail
  FROM verify_result
 GROUP BY run_tag ORDER BY LENGTH(run_tag), run_tag;
