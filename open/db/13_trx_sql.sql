-- 거래 내역을 INSERT ... SELECT 한 문장으로 옮긴다. TOBE로 접속해 실행한다.
TRUNCATE TABLE account_transaction;
SET TIMING ON
INSERT INTO account_transaction (account_no, seq, transacted_at, type, amount, balance_after, cancelled)
SELECT account_no, seq, transacted_at, type, amount, balance_after, cancelled FROM v_trx_src;
COMMIT;
