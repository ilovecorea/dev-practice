-- 병합 결과 확인. CUST 사용자로 접속해 실행한다.
SET LINESIZE 150
SET PAGESIZE 100
SET FEEDBACK OFF
ALTER SESSION SET NLS_DATE_FORMAT = 'YYYY-MM-DD';
COLUMN customer_no FORMAT A11
COLUMN customer_name FORMAT A13
COLUMN merged_into FORMAT A11
COLUMN from_no FORMAT A11
COLUMN to_no FORMAT A11
COLUMN field_name FORMAT A8
COLUMN old_value FORMAT A24
COLUMN new_value FORMAT A24
COLUMN reason FORMAT A18
SELECT customer_no, customer_name, status, merged_into FROM customer ORDER BY customer_no;
SELECT merge_id, from_no, to_no, status, deposit_count, loan_count FROM customer_merge ORDER BY merge_id;
SELECT change_id, customer_no, field_name, old_value, new_value, reason FROM customer_change ORDER BY change_id;
