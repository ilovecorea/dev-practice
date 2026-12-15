-- 6편에서 쓰는 여신 상환 내역. LOAN 사용자로 실행한다.
SET LINESIZE 150
SET PAGESIZE 100
SET FEEDBACK OFF
COLUMN loan_no FORMAT A15
COLUMN account_no FORMAT A11
SELECT repay_id, loan_no, seq, repay_date, interest + principal AS amount, account_no, deposit_tx_id
  FROM loan_repayment
 WHERE repay_id >= 21
 ORDER BY repay_id;
