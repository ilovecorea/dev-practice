-- 마감 실습용 대출의 회차와 상환 내역. LOAN 사용자로 실행한다.
SET LINESIZE 160
COLUMN loan_no FORMAT A15
SELECT s.loan_no, s.seq, TO_CHAR(s.due_date, 'YYYY-MM-DD') AS due_date, s.payment,
       s.paid_interest + s.paid_principal AS paid, s.status
  FROM loan_schedule s
 WHERE s.loan_no IN (SELECT loan_no FROM loan_account WHERE loan_date = DATE '2027-01-25')
   AND s.seq <= 2
 ORDER BY s.loan_no, s.seq;
SELECT r.loan_no, r.seq, TO_CHAR(r.repay_date, 'YYYY-MM-DD') AS repay_date, r.interest + r.principal AS amount, r.deposit_tx_id
  FROM loan_repayment r
 WHERE r.loan_no IN (SELECT loan_no FROM loan_account WHERE loan_date = DATE '2027-01-25')
 ORDER BY r.repay_id;
