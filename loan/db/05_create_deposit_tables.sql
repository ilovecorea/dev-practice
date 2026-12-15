-- 수신 계좌와 거래 내역. DEPOSIT 사용자로 접속해 실행한다.
CREATE SEQUENCE account_no_seq START WITH 1 NOCACHE;
CREATE SEQUENCE deposit_tx_seq START WITH 1 NOCACHE;

CREATE TABLE deposit_account (
  account_no   VARCHAR2(20)  NOT NULL,
  customer_no  VARCHAR2(10)  NOT NULL,
  balance      NUMBER(15)    NOT NULL,
  status       VARCHAR2(10)  DEFAULT 'ACTIVE' NOT NULL,
  created_at   TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_deposit_account PRIMARY KEY (account_no),
  CONSTRAINT ck_deposit_balance CHECK (balance >= 0),
  CONSTRAINT ck_deposit_status CHECK (status IN ('ACTIVE', 'CLOSED'))
);

CREATE TABLE deposit_tx (
  tx_id          NUMBER(12)    NOT NULL,
  account_no     VARCHAR2(20)  NOT NULL,
  tx_type        VARCHAR2(10)  NOT NULL,
  amount         NUMBER(15)    NOT NULL,
  balance_after  NUMBER(15)    NOT NULL,
  ref_no         VARCHAR2(40),
  created_at     TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_deposit_tx PRIMARY KEY (tx_id),
  CONSTRAINT fk_tx_account FOREIGN KEY (account_no) REFERENCES deposit_account (account_no),
  CONSTRAINT ck_tx_type CHECK (tx_type IN ('DEPOSIT', 'WITHDRAW')),
  CONSTRAINT ck_tx_amount CHECK (amount > 0)
);
