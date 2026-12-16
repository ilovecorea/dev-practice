-- 결함을 고친 뒤에도 계산 시작일이 다른 계좌를 정제 기록과 함께 본다. TOBE로 접속해 실행한다.
SET LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN acct_no FORMAT A12
COLUMN a_open  FORMAT A8
COLUMN a_strt  FORMAT A8
COLUMN t_strt  FORMAT A8
COLUMN rule_id FORMAT A7
COLUMN a_js    FORMAT 999,999,999
COLUMN t_js    FORMAT 999,999,999
SELECT a.acct_no, m.open_dt a_open, a.strt_dt a_strt, TO_CHAR(t.start_date, 'YYYYMMDD') t_strt,
       l.rule_id, a.jeoksu a_js, t.jeoksu t_js
  FROM asis.int_stl a
  JOIN interest_settlement t ON t.account_no = a.acct_no AND t.base_date = DATE '2026-06-21'
  JOIN asis.acct_mst m ON m.acct_no = a.acct_no
  LEFT JOIN cleanse_list l ON l.key_value = a.acct_no AND l.run_tag = 'RUN2'
 WHERE a.base_dt = '20260621' AND a.strt_dt <> TO_CHAR(t.start_date, 'YYYYMMDD')
 ORDER BY a.acct_no;
