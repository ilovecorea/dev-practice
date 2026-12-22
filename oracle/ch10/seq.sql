BEGIN
  EXECUTE IMMEDIATE 'DROP SEQUENCE account_no_seq';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -2289 THEN RAISE; END IF;
END;
/
CREATE SEQUENCE account_no_seq START WITH 8 NOCACHE;
SELECT account_no_seq.CURRVAL FROM dual;
SELECT '110-01-' || LPAD(account_no_seq.NEXTVAL, 6, '0') AS new_account_no FROM dual;
SELECT account_no_seq.CURRVAL FROM dual;
ROLLBACK;
SELECT '110-01-' || LPAD(account_no_seq.NEXTVAL, 6, '0') AS new_account_no FROM dual;
