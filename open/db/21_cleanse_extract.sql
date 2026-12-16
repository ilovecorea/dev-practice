-- 정제 규칙을 적용해 정제 대상과 정제 값을 CLEANSE_LIST에 기록한다. ASIS는 고치지 않는다. TOBE로 접속해 실행한다.
DEFINE run = 'RUN2'
SET VERIFY OFF
DELETE FROM cleanse_list WHERE run_tag = '&run';

-- R01: 이름 끝의 공백을 지운다.
INSERT INTO cleanse_list (run_tag, rule_id, action, table_name, key_value, column_name, before_value, after_value)
SELECT '&run', 'R01', 'FIX', 'CUST_MST', cust_no, 'CUST_NM', cust_nm, RTRIM(cust_nm)
  FROM asis.cust_mst WHERE cust_nm <> RTRIM(cust_nm);

-- R02: 날짜로 바꿀 수 없는 생년월일은 비워서 옮기고, 이행 뒤 업무 담당자가 사후 처리한다.
INSERT INTO cleanse_list (run_tag, rule_id, action, table_name, key_value, column_name, before_value, after_value)
SELECT '&run', 'R02', 'FIX', 'CUST_MST', cust_no, 'BIRTH_DT', birth_dt, NULL
  FROM asis.cust_mst
 WHERE birth_dt IS NOT NULL AND VALIDATE_CONVERSION(birth_dt AS DATE, 'YYYYMMDD') = 0;

-- R03: 날짜로 바꿀 수 없는 개설일은 그 계좌의 첫 거래일로 바꾼다.
INSERT INTO cleanse_list (run_tag, rule_id, action, table_name, key_value, column_name, before_value, after_value)
SELECT '&run', 'R03', 'FIX', 'ACCT_MST', a.acct_no, 'OPEN_DT', a.open_dt,
       (SELECT MIN(t.trx_dt) FROM asis.trx_hist t WHERE t.acct_no = a.acct_no)
  FROM asis.acct_mst a WHERE VALIDATE_CONVERSION(a.open_dt AS DATE, 'YYYYMMDD') = 0;

-- R04: 고객이 없는 계좌는 이행에서 제외하고, 업무 담당자가 이전 시스템에서 고객을 확인한다.
INSERT INTO cleanse_list (run_tag, rule_id, action, table_name, key_value, column_name, before_value, after_value)
SELECT '&run', 'R04', 'EXCL', 'ACCT_MST', a.acct_no, 'BAL', a.bal, NULL
  FROM asis.acct_mst a WHERE NOT EXISTS (SELECT 1 FROM asis.cust_mst c WHERE c.cust_no = a.cust_no);

-- R05: 잔액이 마지막 거래의 거래 후 잔액과 다른 계좌는 그대로 옮기고, 업무 담당자에게 확인을 요청한다.
INSERT INTO cleanse_list (run_tag, rule_id, action, table_name, key_value, column_name, before_value, after_value)
SELECT '&run', 'R05', 'CHECK', 'ACCT_MST', a.acct_no, 'BAL', a.bal, t.last_bal
  FROM asis.acct_mst a
  JOIN (SELECT acct_no, MAX(aft_bal) KEEP (DENSE_RANK LAST ORDER BY trx_seq) last_bal
          FROM asis.trx_hist GROUP BY acct_no) t ON t.acct_no = a.acct_no
 WHERE a.bal <> t.last_bal;
COMMIT;

SET LINESIZE 100 PAGESIZE 100
SELECT rule_id, action, COUNT(*) cnt FROM cleanse_list WHERE run_tag = '&run' GROUP BY rule_id, action ORDER BY 1;
