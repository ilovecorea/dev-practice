-- APPEND 힌트로 거래 내역을 옮긴다. 외래키가 켜져 있을 때 실행 계획을 함께 확인한다. TOBE로 접속해 실행한다.
SET LINESIZE 100 PAGESIZE 100
TRUNCATE TABLE account_transaction;
EXPLAIN PLAN FOR
INSERT /*+ APPEND */ INTO account_transaction (account_no, seq, transacted_at, type, amount, balance_after, cancelled)
SELECT account_no, seq, transacted_at, type, amount, balance_after, cancelled FROM v_trx_src;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY(NULL, NULL, 'BASIC'));

SET TIMING ON
INSERT /*+ APPEND */ INTO account_transaction (account_no, seq, transacted_at, type, amount, balance_after, cancelled)
SELECT account_no, seq, transacted_at, type, amount, balance_after, cancelled FROM v_trx_src;
COMMIT;
