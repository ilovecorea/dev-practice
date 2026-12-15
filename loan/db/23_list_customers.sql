-- 공통 고객 원장 목록. CUST 사용자로 접속해 실행한다.
SET LINESIZE 150
SET PAGESIZE 100
COLUMN customer_no FORMAT A11
COLUMN customer_name FORMAT A10
COLUMN rn_masked FORMAT A14
COLUMN rn_hash FORMAT A16
SELECT customer_no, customer_name, rn_masked, SUBSTR(rn_hash, 1, 16) AS rn_hash,
       UTL_RAW.LENGTH(rn_enc) AS enc_bytes, status
  FROM customer ORDER BY customer_no;
SELECT COUNT(*) AS load_rows FROM customer_load;
