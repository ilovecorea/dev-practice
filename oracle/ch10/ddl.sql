BEGIN
  EXECUTE IMMEDIATE 'DROP TABLE daily_balance PURGE';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -942 THEN RAISE; END IF;
END;
/
UPDATE account SET balance = balance + 1 WHERE account_no = '110-01-000010';
CREATE TABLE daily_balance (
  base_date   DATE,
  account_no  VARCHAR2(20),
  balance     NUMBER(15),
  CONSTRAINT daily_balance_pk PRIMARY KEY (base_date, account_no)
);
ROLLBACK;
SELECT balance FROM account WHERE account_no = '110-01-000010';
UPDATE account SET balance = balance - 1 WHERE account_no = '110-01-000010';
COMMIT;
