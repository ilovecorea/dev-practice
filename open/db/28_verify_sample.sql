-- 업무 검증용 표본: 계좌를 무작위로 뽑아 이전 시스템과 새 시스템의 값을 나란히 보여 준다. TOBE로 접속해 실행한다.
-- SEED를 고정하면 같은 DB에서는 매번 같은 계좌가 뽑힌다.
SET LINESIZE 150 PAGESIZE 100 TAB OFF
COLUMN acct_no   FORMAT A14
COLUMN asis_nm   FORMAT A10
COLUMN tobe_nm   FORMAT A10
COLUMN asis_prd  FORMAT A4
COLUMN tobe_prd  FORMAT A9
COLUMN asis_st   FORMAT A3
COLUMN tobe_st   FORMAT A9
COLUMN asis_bal  FORMAT 999,999,999
COLUMN tobe_bal  FORMAT 999,999,999
COLUMN asis_trx  FORMAT 9999
COLUMN tobe_trx  FORMAT 9999
WITH s AS (SELECT account_no FROM account SAMPLE (0.01) SEED (42) FETCH FIRST 5 ROWS ONLY)
SELECT a.acct_no,
       c.cust_nm asis_nm, n.customer_name tobe_nm,
       a.prd_cd asis_prd, t.product_code tobe_prd,
       a.acct_st asis_st, t.status tobe_st,
       a.bal asis_bal, t.balance tobe_bal,
       (SELECT COUNT(*) FROM asis.trx_hist h WHERE h.acct_no = a.acct_no) asis_trx,
       (SELECT COUNT(*) FROM account_transaction x WHERE x.account_no = a.acct_no) tobe_trx
  FROM s
  JOIN asis.acct_mst a ON a.acct_no = s.account_no
  JOIN asis.cust_mst c ON c.cust_no = a.cust_no
  JOIN account t ON t.account_no = s.account_no
  JOIN customer n ON n.customer_id = t.customer_id
 ORDER BY a.acct_no;
