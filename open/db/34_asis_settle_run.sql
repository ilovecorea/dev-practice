-- 이전 시스템에서 2026년 6월 결산(기준일 6월 21일, 계산 기간 2025-12-22 ~ 2026-06-21)을 실행한다. ASIS로 접속해 실행한다.
SET TIMING ON
EXEC p_int_stl('20260621', '20251222', '20260621')
SET TIMING OFF
SELECT COUNT(*) accts, SUM(int_amt) int_sum, SUM(itax_amt) itax_sum, SUM(ltax_amt) ltax_sum
  FROM int_stl WHERE base_dt = '20260621';
