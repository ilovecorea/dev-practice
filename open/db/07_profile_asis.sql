-- 매핑 정의에 앞서 ASIS 데이터의 실제 값을 확인한다(데이터 프로파일링). ASIS로 접속해 실행한다.
SET LINESIZE 100 PAGESIZE 100 TAB OFF
COLUMN col FORMAT A18
COLUMN val FORMAT A10
COLUMN cnt FORMAT 9,999,999

-- 1. 코드 컬럼에 실제로 들어 있는 값과 건수
SELECT 'CUST_MST.CUST_TP' col, cust_tp val, COUNT(*) cnt FROM cust_mst GROUP BY cust_tp
UNION ALL SELECT 'ACCT_MST.PRD_CD', prd_cd, COUNT(*) FROM acct_mst GROUP BY prd_cd
UNION ALL SELECT 'ACCT_MST.ACCT_ST', acct_st, COUNT(*) FROM acct_mst GROUP BY acct_st
UNION ALL SELECT 'TRX_HIST.TRX_CD', trx_cd, COUNT(*) FROM trx_hist GROUP BY trx_cd
UNION ALL SELECT 'TRX_HIST.CNCL_YN', cncl_yn, COUNT(*) FROM trx_hist GROUP BY cncl_yn
 ORDER BY 1, 2;

-- 2. 날짜 컬럼 가운데 비어 있거나 날짜로 바꿀 수 없는 값의 건수
COLUMN null_cnt FORMAT 9,999,999
COLUMN bad_cnt FORMAT 9,999,999
SELECT 'CUST_MST.BIRTH_DT' col, COUNT(*) - COUNT(birth_dt) null_cnt,
       COUNT(CASE WHEN birth_dt IS NOT NULL AND VALIDATE_CONVERSION(birth_dt AS DATE, 'YYYYMMDD') = 0 THEN 1 END) bad_cnt FROM cust_mst
UNION ALL SELECT 'CUST_MST.REG_DT', COUNT(*) - COUNT(reg_dt),
       COUNT(CASE WHEN reg_dt IS NOT NULL AND VALIDATE_CONVERSION(reg_dt AS DATE, 'YYYYMMDD') = 0 THEN 1 END) FROM cust_mst
UNION ALL SELECT 'ACCT_MST.OPEN_DT', COUNT(*) - COUNT(open_dt),
       COUNT(CASE WHEN open_dt IS NOT NULL AND VALIDATE_CONVERSION(open_dt AS DATE, 'YYYYMMDD') = 0 THEN 1 END) FROM acct_mst
UNION ALL SELECT 'ACCT_MST.CLS_DT', COUNT(*) - COUNT(cls_dt),
       COUNT(CASE WHEN cls_dt IS NOT NULL AND VALIDATE_CONVERSION(cls_dt AS DATE, 'YYYYMMDD') = 0 THEN 1 END) FROM acct_mst
UNION ALL SELECT 'TRX_HIST.TRX_DT+TM', COUNT(*) - COUNT(CASE WHEN trx_dt IS NOT NULL AND trx_tm IS NOT NULL THEN 1 END),
       COUNT(CASE WHEN VALIDATE_CONVERSION(trx_dt || trx_tm AS DATE, 'YYYYMMDDHH24MISS') = 0 THEN 1 END) FROM trx_hist;

-- 3. 비어 있는 값이 어느 고객 구분, 계좌 상태에 있는지
SELECT 'BIRTH_DT IS NULL' col, cust_tp val, COUNT(*) cnt FROM cust_mst WHERE birth_dt IS NULL GROUP BY cust_tp
UNION ALL SELECT 'CLS_DT IS NULL', acct_st, COUNT(*) FROM acct_mst WHERE cls_dt IS NULL GROUP BY acct_st
 ORDER BY 1, 2;

-- 4. 길이와 범위
COLUMN max_len FORMAT 999
SELECT 'CUST_MST.CUST_NM' col, MAX(LENGTH(cust_nm)) max_len, COUNT(*) - COUNT(cust_nm) null_cnt FROM cust_mst
UNION ALL SELECT 'ACCT_MST.ACCT_NO', MAX(LENGTH(acct_no)), 0 FROM acct_mst
UNION ALL SELECT 'ACCT_MST.BRCH_CD', MAX(LENGTH(brch_cd)), COUNT(*) - COUNT(brch_cd) FROM acct_mst;

COLUMN min_amt FORMAT 999,999,999
COLUMN max_amt FORMAT 999,999,999
SELECT (SELECT MIN(trx_amt) FROM trx_hist) min_amt, (SELECT MAX(trx_amt) FROM trx_hist) max_amt,
       (SELECT MIN(bal) FROM acct_mst) min_bal, (SELECT MAX(trx_seq) FROM trx_hist) max_seq
  FROM dual;
