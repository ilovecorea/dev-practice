-- 질권 설정 내역과 담보 예금의 거래 내역. DEPOSIT 사용자로 실행한다.
SET LINESIZE 120
SET PAGESIZE 100
COLUMN account_no FORMAT A12
COLUMN loan_no FORMAT A15
COLUMN product_type FORMAT A7
COLUMN ref_no FORMAT A36
SELECT pledge_id, account_no, loan_no, amount, status FROM deposit_pledge ORDER BY pledge_id;
SELECT account_no, product_type, balance, status FROM deposit_account WHERE customer_no = 'C000000003' ORDER BY account_no;
SELECT t.tx_id, t.account_no, t.tx_type, t.amount, t.balance_after, t.ref_no
  FROM deposit_tx t JOIN deposit_account a ON a.account_no = t.account_no
 WHERE a.customer_no = 'C000000003'
 ORDER BY t.tx_id;
