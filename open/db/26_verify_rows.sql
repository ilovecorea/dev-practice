-- 물리적 정당성: 행과 컬럼 값을 전수 대조한다. 값이 다른 행은 모두 정제 기록으로 설명되어야 한다. TOBE로 접속해 실행한다.
DEFINE run = 'RUN2'
SET VERIFY OFF FEEDBACK OFF TIMING ON
DELETE FROM verify_result WHERE run_tag = '&run' AND check_type = 'ROW';

-- 고객: 컬럼마다 값이 다른 행 수(diff)와, 그 가운데 정제 기록에 없는 행 수(unexplained)를 센다.
INSERT INTO verify_result (run_tag, check_id, check_type, item, asis_val, excl_val, tobe_val, diff, result)
WITH d AS (
  SELECT c.cust_no,
         CASE WHEN DECODE(n.customer_name, c.cust_nm, 0, 1) = 1 THEN 1 ELSE 0 END nm_diff,
         CASE WHEN c.birth_dt IS NULL AND n.birth_date IS NULL THEN 0
              WHEN VALIDATE_CONVERSION(c.birth_dt AS DATE, 'YYYYMMDD') = 1
                   AND n.birth_date = TO_DATE(c.birth_dt, 'YYYYMMDD') THEN 0
              ELSE 1 END bd_diff
    FROM asis.cust_mst c JOIN customer n ON n.legacy_cust_no = c.cust_no
)
SELECT '&run', 'R-CUST-NM', 'ROW', '고객 이름이 다른 행', NULL, NULL, NULL,
       SUM(nm_diff),
       CASE WHEN SUM(CASE WHEN nm_diff = 1 AND NOT EXISTS (SELECT 1 FROM cleanse_list l
                       WHERE l.run_tag = '&run' AND l.rule_id = 'R01' AND l.key_value = d.cust_no)
                     THEN 1 ELSE 0 END) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM d
UNION ALL
SELECT '&run', 'R-CUST-BD', 'ROW', '고객 생년월일이 다른 행', NULL, NULL, NULL,
       SUM(bd_diff),
       CASE WHEN SUM(CASE WHEN bd_diff = 1 AND NOT EXISTS (SELECT 1 FROM cleanse_list l
                       WHERE l.run_tag = '&run' AND l.rule_id = 'R02' AND l.key_value = d.cust_no)
                     THEN 1 ELSE 0 END) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM d;

-- 계좌: 코드 매핑을 적용한 값과 비교한다. 개설일이 다른 행은 R03 정제 기록에 있어야 한다.
INSERT INTO verify_result (run_tag, check_id, check_type, item, asis_val, excl_val, tobe_val, diff, result)
WITH d AS (
  SELECT a.acct_no,
         CASE WHEN n.customer_id = TO_NUMBER(SUBSTR(a.cust_no, 2)) AND n.product_code = mp.tobe_code
                   AND n.status = ms.tobe_code AND n.balance = a.bal AND n.branch_code = a.brch_cd
                   AND DECODE(n.closed_on, TO_DATE(a.cls_dt, 'YYYYMMDD'), 0, 1) = 0
              THEN 0 ELSE 1 END etc_diff,
         CASE WHEN VALIDATE_CONVERSION(a.open_dt AS DATE, 'YYYYMMDD') = 1
                   AND n.opened_on = TO_DATE(a.open_dt, 'YYYYMMDD') THEN 0 ELSE 1 END od_diff
    FROM asis.acct_mst a
    JOIN account n ON n.account_no = a.acct_no
    JOIN code_map mp ON mp.code_group = 'PRD_CD'  AND mp.asis_code = a.prd_cd
    JOIN code_map ms ON ms.code_group = 'ACCT_ST' AND ms.asis_code = a.acct_st
)
SELECT '&run', 'R-ACCT-OD', 'ROW', '계좌 개설일이 다른 행', NULL, NULL, NULL,
       SUM(od_diff),
       CASE WHEN SUM(CASE WHEN od_diff = 1 AND NOT EXISTS (SELECT 1 FROM cleanse_list l
                       WHERE l.run_tag = '&run' AND l.rule_id = 'R03' AND l.key_value = d.acct_no)
                     THEN 1 ELSE 0 END) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM d
UNION ALL
SELECT '&run', 'R-ACCT-ETC', 'ROW', '계좌의 나머지 컬럼이 다른 행', NULL, NULL, NULL,
       SUM(etc_diff), CASE WHEN SUM(etc_diff) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM d;

-- 거래 내역: 이전 시스템을 변환한 행과 새 시스템의 행을 MINUS로 양쪽 방향 모두 비교한다.
INSERT INTO verify_result (run_tag, check_id, check_type, item, asis_val, excl_val, tobe_val, diff, result)
WITH src AS (
  SELECT t.acct_no, t.trx_seq, TO_DATE(t.trx_dt || t.trx_tm, 'YYYYMMDDHH24MISS') dt,
         m.tobe_code tp, t.trx_amt, t.aft_bal, t.cncl_yn
    FROM asis.trx_hist t
    JOIN code_map m ON m.code_group = 'TRX_CD' AND m.asis_code = t.trx_cd
   WHERE NOT EXISTS (SELECT 1 FROM cleanse_list l
                      WHERE l.run_tag = '&run' AND l.action = 'EXCL' AND l.key_value = t.acct_no)
),
tgt AS (
  SELECT account_no, seq, transacted_at, type, amount, balance_after, cancelled FROM account_transaction
),
x AS (
  SELECT (SELECT COUNT(*) FROM (SELECT * FROM src MINUS SELECT * FROM tgt)) only_asis,
         (SELECT COUNT(*) FROM (SELECT * FROM tgt MINUS SELECT * FROM src)) only_tobe
    FROM dual
)
SELECT '&run', 'R-TRX-ASIS', 'ROW', '이전 시스템에만 있는 거래 행', NULL, NULL, NULL,
       only_asis, CASE WHEN only_asis = 0 THEN 'PASS' ELSE 'FAIL' END FROM x
UNION ALL
SELECT '&run', 'R-TRX-TOBE', 'ROW', '새 시스템에만 있는 거래 행', NULL, NULL, NULL,
       only_tobe, CASE WHEN only_tobe = 0 THEN 'PASS' ELSE 'FAIL' END FROM x;
COMMIT;
SET TIMING OFF

SET LINESIZE 100 PAGESIZE 100 TAB OFF
COLUMN check_id FORMAT A12
COLUMN item     FORMAT A30
COLUMN diff     FORMAT 999,999
COLUMN result   FORMAT A6
SELECT check_id, item, diff, result
  FROM verify_result WHERE run_tag = '&run' AND check_type = 'ROW' ORDER BY check_id;
