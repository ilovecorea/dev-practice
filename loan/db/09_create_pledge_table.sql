-- 예금 상품 종류와 질권 설정 내역. DEPOSIT 사용자로 접속해 실행한다.
ALTER TABLE deposit_account ADD (
  product_type VARCHAR2(10) DEFAULT 'DEMAND' NOT NULL,
  CONSTRAINT ck_deposit_product CHECK (product_type IN ('DEMAND', 'TIME'))
);

CREATE SEQUENCE pledge_seq START WITH 1 NOCACHE;

CREATE TABLE deposit_pledge (
  pledge_id    NUMBER(12)    NOT NULL,
  account_no   VARCHAR2(20)  NOT NULL,
  loan_no      VARCHAR2(14)  NOT NULL,
  amount       NUMBER(15)    NOT NULL,
  status       VARCHAR2(10)  DEFAULT 'ACTIVE' NOT NULL,
  created_at   TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  closed_at    TIMESTAMP,
  CONSTRAINT pk_deposit_pledge PRIMARY KEY (pledge_id),
  CONSTRAINT fk_pledge_account FOREIGN KEY (account_no) REFERENCES deposit_account (account_no),
  CONSTRAINT ck_pledge_amount CHECK (amount > 0),
  CONSTRAINT ck_pledge_status CHECK (status IN ('ACTIVE', 'RELEASED', 'EXECUTED'))
);

-- 한 계좌에 설정 중인 질권은 하나만 둔다.
CREATE UNIQUE INDEX ux_pledge_active ON deposit_pledge (CASE WHEN status = 'ACTIVE' THEN account_no END);
