-- 새 시스템에서 2026년 6월 결산을 실행한다. TOBE로 접속해 실행한다.
SET TIMING ON
EXEC p_settle_interest(DATE '2026-06-21', DATE '2025-12-22', DATE '2026-06-21')
SET TIMING OFF
SELECT COUNT(*) accts, SUM(interest) int_sum, SUM(income_tax) itax_sum, SUM(local_tax) ltax_sum
  FROM interest_settlement WHERE base_date = DATE '2026-06-21';
