-- 6편에서 쓰는 수신 거래 내역. DEPOSIT 사용자로 실행한다.
SET LINESIZE 150
SET PAGESIZE 100
SET FEEDBACK OFF
COLUMN account_no FORMAT A11
COLUMN tx_type FORMAT A8
COLUMN ref_no FORMAT A36
SELECT tx_id, account_no, tx_type, amount, balance_after, ref_no, cancel_tx_id
  FROM deposit_tx
 WHERE tx_id >= 31
 ORDER BY tx_id;
