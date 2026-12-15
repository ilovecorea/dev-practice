-- 수신 계좌의 거래 내역. DEPOSIT 사용자로 실행한다.
SET LINESIZE 120
COLUMN account_no FORMAT A12
COLUMN ref_no FORMAT A30
SELECT tx_id, account_no, tx_type, amount, balance_after, ref_no
  FROM deposit_tx
 WHERE account_no = 'D000000001'
 ORDER BY tx_id;
