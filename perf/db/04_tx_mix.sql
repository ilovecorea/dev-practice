set lines 120 pages 100
-- 1) 1분 단위 거래 건수가 가장 많은 3개 구간
SELECT TO_CHAR(TRUNC(tx_time, 'MI'), 'HH24:MI') AS minute, COUNT(*) AS cnt
FROM tx_log
GROUP BY TRUNC(tx_time, 'MI')
ORDER BY cnt DESC
FETCH FIRST 3 ROWS ONLY;

-- 2) 하루 전체와 피크 1분(가장 많은 1분)의 거래 비율
WITH peak AS (
  SELECT TRUNC(tx_time, 'MI') AS minute
  FROM tx_log
  GROUP BY TRUNC(tx_time, 'MI')
  ORDER BY COUNT(*) DESC
  FETCH FIRST 1 ROW ONLY
)
SELECT t.tx_code,
       COUNT(*) AS day_cnt,
       ROUND(RATIO_TO_REPORT(COUNT(*)) OVER () * 100, 1) AS day_pct,
       COUNT(p.minute) AS peak_cnt,
       ROUND(RATIO_TO_REPORT(COUNT(p.minute)) OVER () * 100, 1) AS peak_pct
FROM tx_log t
LEFT JOIN peak p ON TRUNC(t.tx_time, 'MI') = p.minute
GROUP BY t.tx_code
ORDER BY day_cnt DESC;
