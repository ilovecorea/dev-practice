-- 지급정지 내역과 고객 C000000001의 계좌, 거래 내역. DEPOSIT 사용자로 실행한다.
SET LINESIZE 120
SET PAGESIZE 100
COLUMN account_no FORMAT A12
COLUMN ref_no FORMAT A28
COLUMN product_type FORMAT A7
SELECT hold_id, account_no, reason, ref_no, status FROM deposit_hold ORDER BY hold_id;
SELECT account_no, product_type, balance, status FROM deposit_account WHERE customer_no = 'C000000001' ORDER BY account_no;
SELECT t.tx_id, t.account_no, t.tx_type, t.amount, t.balance_after, t.ref_no
  FROM deposit_tx t JOIN deposit_account a ON a.account_no = t.account_no
 WHERE a.customer_no = 'C000000001' AND t.tx_id >= 18
 ORDER BY t.tx_id;
