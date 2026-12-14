CREATE TABLE IF NOT EXISTS customer (
  customer_id   NUMBER GENERATED ALWAYS AS IDENTITY,
  customer_name VARCHAR2(50 CHAR) NOT NULL,
  birth_date    DATE,
  created_at    TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT customer_pk PRIMARY KEY (customer_id)
);
CREATE TABLE IF NOT EXISTS account (
  account_no    VARCHAR2(20 BYTE),
  customer_id   NUMBER NOT NULL,
  product_code  VARCHAR2(10 BYTE) NOT NULL,
  balance       NUMBER(15) DEFAULT 0 NOT NULL,
  interest_rate NUMBER(5,3) DEFAULT 0 NOT NULL,
  status        VARCHAR2(10 BYTE) DEFAULT 'ACTIVE' NOT NULL,
  opened_on     DATE DEFAULT TRUNC(SYSDATE) NOT NULL,
  closed_on     DATE,
  CONSTRAINT account_pk PRIMARY KEY (account_no),
  CONSTRAINT account_customer_fk FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
  CONSTRAINT account_balance_ck CHECK (balance >= 0),
  CONSTRAINT account_status_ck CHECK (status IN ('ACTIVE', 'DORMANT', 'CLOSED'))
);
CREATE TABLE IF NOT EXISTS txn (
  txn_id        NUMBER GENERATED ALWAYS AS IDENTITY,
  account_no    VARCHAR2(20 BYTE) NOT NULL,
  txn_type      VARCHAR2(10 BYTE) NOT NULL,
  amount        NUMBER(15) NOT NULL,
  balance_after NUMBER(15) NOT NULL,
  txn_at        TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
  memo          VARCHAR2(100 CHAR),
  CONSTRAINT txn_pk PRIMARY KEY (txn_id),
  CONSTRAINT txn_account_fk FOREIGN KEY (account_no) REFERENCES account (account_no),
  CONSTRAINT txn_type_ck CHECK (txn_type IN ('DEPOSIT', 'WITHDRAW')),
  CONSTRAINT txn_amount_ck CHECK (amount > 0)
);
