-- 시간대별 거래 건수, 오류율, 처리 시간을 출력하고 기준을 넘은 시간대를 표시한다. TOBE로 접속해 실행한다.
-- 업무 오류(E1xx)는 고객의 요청이 규칙에 맞지 않아 거절한 거래이고, 시스템 오류(E9xx)는 시스템이 처리하지 못한 거래다.
DEFINE sys_err_warn = 0.5
DEFINE sys_err_crit = 2
SET VERIFY OFF LINESIZE 140 PAGESIZE 100 TAB OFF
COLUMN hh        FORMAT A5   HEADING '시간대'
COLUMN cnt       FORMAT 99,999 HEADING '건수'
COLUMN biz_pct   FORMAT 990.00 HEADING '업무오류%'
COLUMN sys_pct   FORMAT 990.00 HEADING '시스템오류%'
COLUMN avg_ms    FORMAT 990.000 HEADING '평균ms'
COLUMN p95_ms    FORMAT 990.000 HEADING 'p95ms'
COLUMN status    FORMAT A6   HEADING '판정'
SELECT TO_CHAR(requested_at, 'HH24') || '시' hh,
       COUNT(*) cnt,
       100 * COUNT(CASE WHEN result_code LIKE 'E1%' THEN 1 END) / COUNT(*) biz_pct,
       100 * COUNT(CASE WHEN result_code LIKE 'E9%' THEN 1 END) / COUNT(*) sys_pct,
       AVG(elapsed_ms) avg_ms,
       PERCENTILE_CONT(0.95) WITHIN GROUP (ORDER BY elapsed_ms) p95_ms,
       CASE WHEN 100 * COUNT(CASE WHEN result_code LIKE 'E9%' THEN 1 END) / COUNT(*) >= &sys_err_crit THEN '장애'
            WHEN 100 * COUNT(CASE WHEN result_code LIKE 'E9%' THEN 1 END) / COUNT(*) >= &sys_err_warn THEN '주의'
            ELSE '정상' END status
  FROM online_trx_log
 GROUP BY TO_CHAR(requested_at, 'HH24')
 ORDER BY 1;
