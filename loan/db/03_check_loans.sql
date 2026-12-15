-- 대출 원장과 스케줄 합계를 맞춰 본다. LOAN 사용자로 실행한다.
SET LINESIZE 120
COLUMN loan_no FORMAT A15
COLUMN repay_method FORMAT A16
SELECT a.loan_no, a.repay_method, a.loan_amount, a.maturity_date,
       SUM(s.principal) AS sum_principal, SUM(s.interest) AS sum_interest, COUNT(*) AS cnt
  FROM loan_account a
  JOIN loan_schedule s ON s.loan_no = a.loan_no
 GROUP BY a.loan_no, a.repay_method, a.loan_amount, a.maturity_date
 ORDER BY a.loan_no;
