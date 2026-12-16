-- 거래 내역을 BULK COLLECT로 1만 건씩 읽고 FORALL로 한 번에 INSERT한다. TOBE로 접속해 실행한다.
TRUNCATE TABLE account_transaction;
SET TIMING ON SERVEROUTPUT ON
DECLARE
  CURSOR c IS SELECT * FROM v_trx_src;
  TYPE t_rows IS TABLE OF c%ROWTYPE;
  v_rows t_rows;
  v_cnt  PLS_INTEGER := 0;
BEGIN
  OPEN c;
  LOOP
    FETCH c BULK COLLECT INTO v_rows LIMIT 10000;
    EXIT WHEN v_rows.COUNT = 0;
    FORALL i IN 1 .. v_rows.COUNT
      INSERT INTO account_transaction VALUES v_rows(i);
    v_cnt := v_cnt + v_rows.COUNT;
  END LOOP;
  CLOSE c;
  COMMIT;
  DBMS_OUTPUT.PUT_LINE(v_cnt || ' rows inserted');
END;
/
