-- 두 시스템의 결산 결과를 계좌별로 대조한다. TOBE로 접속해 실행한다(ASIS.INT_STL 조회 권한 필요).
DEFINE run = 'RUN2'
SET VERIFY OFF LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN item FORMAT A34
COLUMN val  FORMAT 999,999,999,999
WITH c AS (
  SELECT a.acct_no a_no, t.account_no t_no,
         a.int_amt a_int, t.interest t_int,
         a.itax_amt + a.ltax_amt a_tax, t.income_tax + t.local_tax t_tax
    FROM (SELECT * FROM asis.int_stl WHERE base_dt = '20260621') a
    FULL OUTER JOIN (SELECT * FROM interest_settlement WHERE base_date = DATE '2026-06-21') t
      ON t.account_no = a.acct_no
)
SELECT '이전 시스템 결산 계좌' item, COUNT(a_no) val FROM c
UNION ALL SELECT '새 시스템 결산 계좌', COUNT(t_no) FROM c
UNION ALL SELECT '이전 시스템에만 있는 계좌', COUNT(CASE WHEN t_no IS NULL THEN 1 END) FROM c
UNION ALL SELECT '  그 가운데 이행 제외 계좌', COUNT(CASE WHEN t_no IS NULL AND a_no IN
            (SELECT key_value FROM cleanse_list WHERE run_tag = '&run' AND action = 'EXCL') THEN 1 END) FROM c
UNION ALL SELECT '새 시스템에만 있는 계좌', COUNT(CASE WHEN a_no IS NULL THEN 1 END) FROM c
UNION ALL SELECT '이자가 같은 계좌', COUNT(CASE WHEN a_int = t_int THEN 1 END) FROM c
UNION ALL SELECT '이자가 다른 계좌', COUNT(CASE WHEN a_int <> t_int THEN 1 END) FROM c
UNION ALL SELECT '세금이 다른 계좌', COUNT(CASE WHEN a_tax <> t_tax THEN 1 END) FROM c
UNION ALL SELECT '  그 가운데 이자가 같은 계좌', COUNT(CASE WHEN a_tax <> t_tax AND a_int = t_int THEN 1 END) FROM c
UNION ALL SELECT '이자 합계 차이(이전 - 새)', SUM(a_int - t_int) FROM c WHERE a_no IS NOT NULL AND t_no IS NOT NULL
UNION ALL SELECT '이자 차이가 가장 큰 계좌의 차이', MAX(ABS(a_int - t_int)) FROM c;
