-- 고객과 계좌를 INSERT ... SELECT로 옮긴다. 옮기지 못한 행은 오류 테이블에 기록한다. TOBE로 접속해 실행한다.
SET TIMING ON
INSERT INTO customer (customer_id, customer_name, birth_date, customer_type, registered_on, legacy_cust_no)
SELECT TO_NUMBER(SUBSTR(c.cust_no, 2)), c.cust_nm, TO_DATE(c.birth_dt, 'YYYYMMDD'),
       m.tobe_code, TO_DATE(c.reg_dt, 'YYYYMMDD'), c.cust_no
  FROM asis.cust_mst c
  JOIN code_map m ON m.code_group = 'CUST_TP' AND m.asis_code = c.cust_tp
LOG ERRORS INTO err$_customer ('RUN1') REJECT LIMIT UNLIMITED;

INSERT INTO account (account_no, customer_id, product_code, status, opened_on, closed_on, balance, branch_code)
SELECT a.acct_no, TO_NUMBER(SUBSTR(a.cust_no, 2)), mp.tobe_code, ms.tobe_code,
       TO_DATE(a.open_dt, 'YYYYMMDD'), TO_DATE(a.cls_dt, 'YYYYMMDD'), a.bal, a.brch_cd
  FROM asis.acct_mst a
  JOIN code_map mp ON mp.code_group = 'PRD_CD'  AND mp.asis_code = a.prd_cd
  JOIN code_map ms ON ms.code_group = 'ACCT_ST' AND ms.asis_code = a.acct_st
LOG ERRORS INTO err$_account ('RUN1') REJECT LIMIT UNLIMITED;
COMMIT;
SET TIMING OFF

SET LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN tbl FORMAT A8
COLUMN err FORMAT A70
SELECT 'CUSTOMER' tbl, ora_err_number$ code, SUBSTR(ora_err_mesg$, 1, 70) err, COUNT(*) cnt
  FROM err$_customer GROUP BY ora_err_number$, SUBSTR(ora_err_mesg$, 1, 70)
UNION ALL
SELECT 'ACCOUNT', ora_err_number$, SUBSTR(ora_err_mesg$, 1, 70), COUNT(*)
  FROM err$_account GROUP BY ora_err_number$, SUBSTR(ora_err_mesg$, 1, 70)
 ORDER BY 1 DESC, 2;
