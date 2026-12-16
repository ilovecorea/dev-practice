-- 외래키와 기본키를 모두 끄고 APPEND 힌트로 옮긴 뒤, 기본키와 외래키를 다시 켠다. TOBE로 접속해 실행한다.
TRUNCATE TABLE account_transaction;
ALTER TABLE account_transaction DISABLE CONSTRAINT fk_transaction_account;
ALTER TABLE account_transaction DISABLE CONSTRAINT pk_account_transaction;
SET TIMING ON
INSERT /*+ APPEND */ INTO account_transaction (account_no, seq, transacted_at, type, amount, balance_after, cancelled)
SELECT account_no, seq, transacted_at, type, amount, balance_after, cancelled FROM v_trx_src;
COMMIT;
ALTER TABLE account_transaction ENABLE CONSTRAINT pk_account_transaction;
ALTER TABLE account_transaction ENABLE VALIDATE CONSTRAINT fk_transaction_account;
