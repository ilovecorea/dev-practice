-- 이자가 다른 계좌를 원인별로 나눈다. 규칙을 하나씩 이전 시스템 방식으로 바꿔 다시 계산해 보고, 어느 규칙에서 차이가 나는지 판정한다.
-- TOBE로 접속해 실행한다.
SET LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN cause    FORMAT A28
COLUMN accts    FORMAT 999,999
COLUMN diff_sum FORMAT 999,999,999
COLUMN sample   FORMAT A14
WITH c AS (
  SELECT a.acct_no, a.int_amt a_int, t.interest t_int, a.jeoksu a_js, t.jeoksu t_js,
         a.strt_dt a_strt, TO_CHAR(t.start_date, 'YYYYMMDD') t_strt,
         a.int_rt base_rt, t.interest_exact t_exact
    FROM asis.int_stl a
    JOIN interest_settlement t ON t.account_no = a.acct_no AND t.base_date = DATE '2026-06-21'
   WHERE a.base_dt = '20260621' AND a.int_amt <> t.interest
),
k AS (
  SELECT acct_no, a_int - t_int diff,
         CASE
           WHEN a_js <> t_js AND a_strt <> t_strt THEN '1. 계산 시작일'
           WHEN a_js <> t_js THEN '2. 적수(그 밖의 원인)'
           -- 적수가 같으면 이율 적용과 원 미만 처리를 하나씩 이전 시스템 방식으로 바꿔 본다.
           WHEN ROUND(t_js * base_rt / 36500) <> ROUND(t_exact)
                AND ROUND(t_exact) <> TRUNC(t_exact) THEN '3. 이율 적용 + 원 미만 처리'
           WHEN ROUND(t_js * base_rt / 36500) <> ROUND(t_exact) THEN '4. 이율 적용'
           WHEN ROUND(t_exact) <> TRUNC(t_exact) THEN '5. 원 미만 처리'
           ELSE '6. 설명 안 됨'
         END cause
    FROM c
)
SELECT cause, COUNT(*) accts, SUM(diff) diff_sum, MIN(acct_no) sample
  FROM k GROUP BY cause ORDER BY cause;
