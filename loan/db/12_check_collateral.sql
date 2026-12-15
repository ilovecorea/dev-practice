-- 담보 내역, 대출 상태, 상환 내역. LOAN 사용자로 실행한다.
SET LINESIZE 120
SET PAGESIZE 100
COLUMN loan_no FORMAT A15
COLUMN account_no FORMAT A12
SELECT loan_no, account_no, pledge_id, amount, status FROM loan_collateral ORDER BY loan_no;
SELECT loan_no, loan_amount, balance, maturity_date, status FROM loan_account WHERE customer_no = 'C000000003' ORDER BY loan_no;
SELECT r.repay_id, r.loan_no, r.seq, r.repay_date, r.interest, r.principal, r.account_no, r.deposit_tx_id
  FROM loan_repayment r JOIN loan_account a ON a.loan_no = r.loan_no
 WHERE a.customer_no = 'C000000003'
 ORDER BY r.repay_id;
