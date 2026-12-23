-- 담보 예금 해지 금액 상환의 여신 쪽 상태. LOAN 사용자로 실행한다.
SET LINESIZE 150
SET PAGESIZE 100
SET FEEDBACK OFF
COLUMN loan_no FORMAT A15
COLUMN account_no FORMAT A11
SELECT c.loan_no, c.account_no, c.status AS collateral, a.status AS loan, a.balance, s.status AS seq1
  FROM loan_collateral c
  JOIN loan_account a ON a.loan_no = c.loan_no
  JOIN loan_schedule s ON s.loan_no = c.loan_no AND s.seq = 1
 WHERE c.loan_no = 'L2026122300011';
