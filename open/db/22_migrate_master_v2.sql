-- 정제 값을 반영해 고객과 계좌를 옮긴다. 이행 제외 대상은 옮기지 않는다. TOBE로 접속해 실행한다.
DEFINE run = 'RUN2'
SET VERIFY OFF
SET TIMING ON
INSERT INTO customer (customer_id, customer_name, birth_date, customer_type, registered_on, legacy_cust_no)
SELECT TO_NUMBER(SUBSTR(c.cust_no, 2)),
       NVL(n.after_value, c.cust_nm),
       CASE WHEN b.rule_id IS NOT NULL THEN TO_DATE(b.after_value, 'YYYYMMDD')
            ELSE TO_DATE(c.birth_dt, 'YYYYMMDD') END,
       m.tobe_code, TO_DATE(c.reg_dt, 'YYYYMMDD'), c.cust_no
  FROM asis.cust_mst c
  JOIN code_map m ON m.code_group = 'CUST_TP' AND m.asis_code = c.cust_tp
  LEFT JOIN cleanse_list n ON n.run_tag = '&run' AND n.rule_id = 'R01' AND n.key_value = c.cust_no
  LEFT JOIN cleanse_list b ON b.run_tag = '&run' AND b.rule_id = 'R02' AND b.key_value = c.cust_no
LOG ERRORS INTO err$_customer ('&run') REJECT LIMIT UNLIMITED;

INSERT INTO account (account_no, customer_id, product_code, status, opened_on, closed_on, balance, branch_code)
SELECT a.acct_no, TO_NUMBER(SUBSTR(a.cust_no, 2)), mp.tobe_code, ms.tobe_code,
       TO_DATE(NVL(o.after_value, a.open_dt), 'YYYYMMDD'), TO_DATE(a.cls_dt, 'YYYYMMDD'), a.bal, a.brch_cd
  FROM asis.acct_mst a
  JOIN code_map mp ON mp.code_group = 'PRD_CD'  AND mp.asis_code = a.prd_cd
  JOIN code_map ms ON ms.code_group = 'ACCT_ST' AND ms.asis_code = a.acct_st
  LEFT JOIN cleanse_list o ON o.run_tag = '&run' AND o.rule_id = 'R03' AND o.key_value = a.acct_no
 WHERE NOT EXISTS (SELECT 1 FROM cleanse_list h
                    WHERE h.run_tag = '&run' AND h.action = 'EXCL' AND h.key_value = a.acct_no)
LOG ERRORS INTO err$_account ('&run') REJECT LIMIT UNLIMITED;
COMMIT;
SET TIMING OFF

SELECT 'CUSTOMER' tbl, COUNT(*) err_cnt FROM err$_customer WHERE ora_err_tag$ = '&run'
UNION ALL
SELECT 'ACCOUNT', COUNT(*) FROM err$_account WHERE ora_err_tag$ = '&run';
