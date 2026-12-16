-- 거래 내역을 PL/SQL에서 한 건씩 INSERT해 옮긴다. TOBE로 접속해 실행한다.
TRUNCATE TABLE account_transaction;
SET TIMING ON SERVEROUTPUT ON
DECLARE
  v_cnt PLS_INTEGER := 0;
BEGIN
  FOR r IN (SELECT * FROM v_trx_src) LOOP
    INSERT INTO account_transaction (account_no, seq, transacted_at, type, amount, balance_after, cancelled)
    VALUES (r.account_no, r.seq, r.transacted_at, r.type, r.amount, r.balance_after, r.cancelled);
    v_cnt := v_cnt + 1;
  END LOOP;
  COMMIT;
  DBMS_OUTPUT.PUT_LINE(v_cnt || ' rows inserted');
END;
/
