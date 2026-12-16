-- 원인별 표본 계좌의 계산 근거를 두 시스템에서 나란히 본다. TOBE로 접속해 실행한다.
SET LINESIZE 140 PAGESIZE 100 TAB OFF
COLUMN acct_no  FORMAT A12
COLUMN a_strt   FORMAT A8
COLUMN t_strt   FORMAT A8
COLUMN a_js     FORMAT 999,999,999,999
COLUMN t_js     FORMAT 999,999,999,999
COLUMN a_rt     FORMAT 0.9
COLUMN t_exact  FORMAT 999,999.9999
COLUMN a_int    FORMAT 999,999
COLUMN t_int    FORMAT 999,999
SELECT a.acct_no, a.strt_dt a_strt, TO_CHAR(t.start_date, 'YYYYMMDD') t_strt,
       a.jeoksu a_js, t.jeoksu t_js, a.int_rt a_rt, t.interest_exact t_exact, a.int_amt a_int, t.interest t_int
  FROM asis.int_stl a
  JOIN interest_settlement t ON t.account_no = a.acct_no AND t.base_date = DATE '2026-06-21'
 WHERE a.base_dt = '20260621'
   AND a.acct_no IN ('110000000038', '110000000003', '110000023501')
 ORDER BY a.acct_no;
