-- 통지, 상계, 상환 내역. LOAN 사용자로 실행한다.
SET LINESIZE 150
SET PAGESIZE 100
COLUMN loan_no FORMAT A15
COLUMN account_no FORMAT A12
COLUMN content FORMAT A60
SELECT notice_id, notice_type, sent_date, effective_date, content FROM loan_notice ORDER BY notice_id;
SELECT setoff_id, account_no, hold_id, arrival_date, amount, deposit_tx_id, surplus, surplus_tx_id FROM loan_setoff ORDER BY setoff_id;
SELECT repay_id, seq, repay_date, late_charge, interest, principal, account_no, deposit_tx_id
  FROM loan_repayment WHERE loan_no = 'L2026122300002' ORDER BY repay_id;
SELECT loan_no, balance, accel_date, status FROM loan_account WHERE customer_no = 'C000000001' ORDER BY loan_no;
