-- 여신 마감 작업 상태, 연체 판정, 대사 결과. LOAN 사용자로 실행한다.
SET LINESIZE 160
COLUMN job_id FORMAT A14
COLUMN status FORMAT A8
COLUMN message FORMAT A60
COLUMN loan_no FORMAT A15
COLUMN ref_no FORMAT A16
COLUMN result FORMAT A12
SELECT TO_CHAR(biz_date, 'YYYY-MM-DD') AS biz_date, job_id, status, message
  FROM closing_job ORDER BY biz_date, started_at;
SELECT TO_CHAR(biz_date, 'YYYY-MM-DD') AS biz_date, loan_no, COUNT(*) AS cnt, SUM(unpaid) AS unpaid
  FROM loan_delinquency GROUP BY biz_date, loan_no ORDER BY biz_date, loan_no;
SELECT TO_CHAR(biz_date, 'YYYY-MM-DD') AS biz_date, ref_no, loan_amount, deposit_amount, result
  FROM loan_recon ORDER BY biz_date, ref_no;
