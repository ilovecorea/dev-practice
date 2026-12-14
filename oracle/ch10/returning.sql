SET SERVEROUTPUT ON
DECLARE
  v_old NUMBER;
  v_new NUMBER;
BEGIN
  UPDATE account SET balance = balance + 5000 WHERE account_no = '110-01-000010'
  RETURNING OLD balance, NEW balance INTO v_old, v_new;
  DBMS_OUTPUT.PUT_LINE('old=' || v_old || ', new=' || v_new);
  ROLLBACK;
END;
/
