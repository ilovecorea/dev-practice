-- 고객 번호 변경 이력. DEPOSIT 사용자와 LOAN 사용자로 각각 실행한다.
SET LINESIZE 150
SET PAGESIZE 100
SET FEEDBACK OFF
COLUMN target_no FORMAT A15
COLUMN old_no FORMAT A11
COLUMN new_no FORMAT A11
SELECT merge_id, target_no, old_no, new_no FROM customer_no_change ORDER BY merge_id, target_no;
