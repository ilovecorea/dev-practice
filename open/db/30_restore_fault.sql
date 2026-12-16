-- db/29_inject_fault.sql 로 넣은 오류를 이전 시스템 값으로 되돌린다. TOBE로 접속해 실행한다.
UPDATE account SET balance = (SELECT bal FROM asis.acct_mst WHERE acct_no = '110000007857')
 WHERE account_no = '110000007857';
INSERT INTO account_transaction (account_no, seq, transacted_at, type, amount, balance_after, cancelled)
SELECT account_no, seq, transacted_at, type, amount, balance_after, cancelled
  FROM v_trx_src WHERE account_no = '110000010808' AND seq = 5;
UPDATE customer SET customer_name = (SELECT cust_nm FROM asis.cust_mst WHERE cust_no = customer.legacy_cust_no)
 WHERE customer_id = 51904;
COMMIT;
