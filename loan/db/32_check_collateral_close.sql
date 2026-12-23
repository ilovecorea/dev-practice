-- 담보 예금 해지 금액 상환의 수신 쪽 상태. DEPOSIT 사용자로 실행한다.
SET LINESIZE 150
SET PAGESIZE 100
SET FEEDBACK OFF
COLUMN account_no FORMAT A11
COLUMN ref_no FORMAT A36
SELECT a.account_no, a.status, a.balance, p.pledge_id, p.status AS pledge
  FROM deposit_account a
  LEFT JOIN deposit_pledge p ON p.account_no = a.account_no
 WHERE a.account_no IN ('D000000011', 'D000000012');
SELECT ref_no, req_type, account_no, tx_id, amount FROM deposit_request
 WHERE ref_no LIKE 'L2026122300011%' ORDER BY created_at;
