-- 외래키를 끄고 APPEND 힌트로 옮긴 뒤, 외래키를 다시 켜며 검증한다. TOBE로 접속해 실행한다.
SET LINESIZE 100 PAGESIZE 100
TRUNCATE TABLE account_transaction;
ALTER TABLE account_transaction DISABLE CONSTRAINT fk_transaction_account;
EXPLAIN PLAN FOR
INSERT /*+ APPEND */ INTO account_transaction (account_no, seq, transacted_at, type, amount, balance_after, cancelled)
SELECT account_no, seq, transacted_at, type, amount, balance_after, cancelled FROM v_trx_src;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY(NULL, NULL, 'BASIC'));

SET TIMING ON
INSERT /*+ APPEND */ INTO account_transaction (account_no, seq, transacted_at, type, amount, balance_after, cancelled)
SELECT account_no, seq, transacted_at, type, amount, balance_after, cancelled FROM v_trx_src;
COMMIT;
ALTER TABLE account_transaction ENABLE VALIDATE CONSTRAINT fk_transaction_account;
