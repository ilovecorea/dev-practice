-- 산술적 정당성: 건수와 합계를 "이전 시스템 = 새 시스템 + 이행 제외"로 대조한다. TOBE로 접속해 실행한다.
DEFINE run = 'RUN2'
SET VERIFY OFF FEEDBACK OFF
DELETE FROM verify_result WHERE run_tag = '&run' AND check_type = 'ARITH';

INSERT INTO verify_result (run_tag, check_id, check_type, item, asis_val, excl_val, tobe_val, diff, result)
WITH excl AS (SELECT key_value acct_no FROM cleanse_list WHERE run_tag = '&run' AND action = 'EXCL'),
a AS (  -- 이전 시스템 쪽 값
  SELECT 'A01' id, '고객 수' item, COUNT(*) asis_val, 0 excl_val FROM asis.cust_mst
  UNION ALL
  SELECT 'A02', '계좌 수', COUNT(*), COUNT(e.acct_no)
    FROM asis.acct_mst m LEFT JOIN excl e ON e.acct_no = m.acct_no
  UNION ALL
  SELECT 'A03', '잔액 합계', SUM(m.bal), NVL(SUM(CASE WHEN e.acct_no IS NOT NULL THEN m.bal END), 0)
    FROM asis.acct_mst m LEFT JOIN excl e ON e.acct_no = m.acct_no
  UNION ALL
  SELECT 'A04', '거래 내역 수', COUNT(*), COUNT(e.acct_no)
    FROM asis.trx_hist t LEFT JOIN excl e ON e.acct_no = t.acct_no
  UNION ALL
  SELECT 'A05', '거래 금액 합계', SUM(t.trx_amt), NVL(SUM(CASE WHEN e.acct_no IS NOT NULL THEN t.trx_amt END), 0)
    FROM asis.trx_hist t LEFT JOIN excl e ON e.acct_no = t.acct_no
),
b AS (  -- 새 시스템 쪽 값
  SELECT 'A01' id, COUNT(*) tobe_val FROM customer
  UNION ALL SELECT 'A02', COUNT(*) FROM account
  UNION ALL SELECT 'A03', SUM(balance) FROM account
  UNION ALL SELECT 'A04', COUNT(*) FROM account_transaction
  UNION ALL SELECT 'A05', SUM(amount) FROM account_transaction
)
SELECT '&run', a.id, 'ARITH', a.item, a.asis_val, a.excl_val, b.tobe_val,
       a.asis_val - a.excl_val - b.tobe_val,
       CASE WHEN a.asis_val - a.excl_val - b.tobe_val = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM a JOIN b ON b.id = a.id;

-- 부분 합계: 상품별, 상태별 잔액과 거래 구분별 금액을 코드 매핑으로 맞춰 대조한다.
INSERT INTO verify_result (run_tag, check_id, check_type, item, asis_val, excl_val, tobe_val, diff, result)
WITH excl AS (SELECT key_value acct_no FROM cleanse_list WHERE run_tag = '&run' AND action = 'EXCL'),
a AS (
  SELECT 'B-' || mp.tobe_code grp, '상품별 잔액 ' || mp.tobe_code item,
         SUM(m.bal) asis_val, NVL(SUM(CASE WHEN e.acct_no IS NOT NULL THEN m.bal END), 0) excl_val
    FROM asis.acct_mst m
    JOIN code_map mp ON mp.code_group = 'PRD_CD' AND mp.asis_code = m.prd_cd
    LEFT JOIN excl e ON e.acct_no = m.acct_no
   GROUP BY mp.tobe_code
  UNION ALL
  SELECT 'C-' || ms.tobe_code, '상태별 잔액 ' || ms.tobe_code,
         SUM(m.bal), NVL(SUM(CASE WHEN e.acct_no IS NOT NULL THEN m.bal END), 0)
    FROM asis.acct_mst m
    JOIN code_map ms ON ms.code_group = 'ACCT_ST' AND ms.asis_code = m.acct_st
    LEFT JOIN excl e ON e.acct_no = m.acct_no
   GROUP BY ms.tobe_code
  UNION ALL
  SELECT 'D-' || mt.tobe_code, '거래 구분별 금액 ' || mt.tobe_code,
         SUM(t.trx_amt), NVL(SUM(CASE WHEN e.acct_no IS NOT NULL THEN t.trx_amt END), 0)
    FROM asis.trx_hist t
    JOIN code_map mt ON mt.code_group = 'TRX_CD' AND mt.asis_code = t.trx_cd
    LEFT JOIN excl e ON e.acct_no = t.acct_no
   GROUP BY mt.tobe_code
),
b AS (
  SELECT 'B-' || product_code grp, SUM(balance) tobe_val FROM account GROUP BY product_code
  UNION ALL SELECT 'C-' || status, SUM(balance) FROM account GROUP BY status
  UNION ALL SELECT 'D-' || type, SUM(amount) FROM account_transaction GROUP BY type
)
SELECT '&run', a.grp, 'ARITH', a.item, a.asis_val, a.excl_val, NVL(b.tobe_val, 0),
       a.asis_val - a.excl_val - NVL(b.tobe_val, 0),
       CASE WHEN a.asis_val - a.excl_val - NVL(b.tobe_val, 0) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM a LEFT JOIN b ON b.grp = a.grp;
COMMIT;

SET LINESIZE 130 PAGESIZE 100 TAB OFF
COLUMN check_id FORMAT A12
COLUMN item     FORMAT A26
COLUMN asis_val FORMAT 9,999,999,999,999
COLUMN excl_val FORMAT 999,999,999
COLUMN tobe_val FORMAT 9,999,999,999,999
COLUMN diff     FORMAT 999,999
COLUMN result   FORMAT A6
SELECT check_id, item, asis_val, excl_val, tobe_val, diff, result
  FROM verify_result WHERE run_tag = '&run' AND check_type = 'ARITH' ORDER BY check_id;
