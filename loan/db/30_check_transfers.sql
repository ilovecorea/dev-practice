-- 출금 요청 기록, 아웃박스, 담보 상태. LOAN 사용자로 실행한다.
SET LINESIZE 200
SET PAGESIZE 100
SET FEEDBACK OFF
COLUMN ref_no FORMAT A14
COLUMN loan_no FORMAT A15
COLUMN account_no FORMAT A11
COLUMN message FORMAT A44
COLUMN event_type FORMAT A16
COLUMN payload FORMAT A64
COLUMN last_error FORMAT A32
SELECT ref_no, loan_no, seq, amount, status, deposit_tx_id, message FROM loan_transfer ORDER BY ref_no;
SELECT event_id, event_type, payload, status, attempts, SUBSTR(last_error, 1, 32) AS last_error
  FROM loan_outbox ORDER BY event_id;
SELECT loan_no, account_no, pledge_id, status FROM loan_collateral WHERE loan_no IN ('L2026121500009', 'L2026121500011');
