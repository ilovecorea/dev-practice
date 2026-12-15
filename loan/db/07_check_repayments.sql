-- 회차별 상환 상태와 상환 내역. LOAN 사용자로 실행한다.
SET LINESIZE 120
COLUMN loan_no FORMAT A15
SELECT loan_no, seq, due_date, interest, principal, paid_interest, paid_principal, status
  FROM loan_schedule
 WHERE loan_no = 'L2026120900002' AND seq <= 4
 ORDER BY seq;
SELECT loan_no, balance, status FROM loan_account WHERE loan_no = 'L2026120900002';
COLUMN account_no FORMAT A12
SELECT repay_id, seq, repay_date, interest, principal, interest + principal AS amount, account_no, deposit_tx_id
  FROM loan_repayment
 ORDER BY repay_id;
