-- 수신 마감 작업 상태와 확정 잔액. DEPOSIT 사용자로 실행한다.
SET LINESIZE 160
COLUMN job_id FORMAT A14
COLUMN status FORMAT A8
COLUMN message FORMAT A60
COLUMN account_no FORMAT A12
SELECT TO_CHAR(biz_date, 'YYYY-MM-DD') AS biz_date, job_id, status, message
  FROM closing_job ORDER BY biz_date, started_at;
SELECT TO_CHAR(c.biz_date, 'YYYY-MM-DD') AS biz_date, c.last_tx_id
  FROM deposit_close c ORDER BY c.biz_date;
SELECT TO_CHAR(b.biz_date, 'YYYY-MM-DD') AS biz_date, b.account_no, b.balance AS closed_balance, a.balance AS current_balance
  FROM deposit_daily_balance b JOIN deposit_account a ON a.account_no = b.account_no
 WHERE b.account_no IN ('D000000001', 'D000000003')
 ORDER BY b.biz_date, b.account_no;
