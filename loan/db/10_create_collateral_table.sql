-- 대출의 담보 예금. LOAN 사용자로 접속해 실행한다.
CREATE TABLE loan_collateral (
  loan_no      VARCHAR2(14)  NOT NULL,
  account_no   VARCHAR2(20)  NOT NULL,
  pledge_id    NUMBER(12)    NOT NULL,
  amount       NUMBER(15)    NOT NULL,
  status       VARCHAR2(10)  DEFAULT 'ACTIVE' NOT NULL,
  created_at   TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  closed_at    TIMESTAMP,
  CONSTRAINT pk_loan_collateral PRIMARY KEY (loan_no),
  CONSTRAINT fk_collateral_loan FOREIGN KEY (loan_no) REFERENCES loan_account (loan_no),
  CONSTRAINT ck_collateral_status CHECK (status IN ('ACTIVE', 'RELEASED', 'EXECUTED'))
);
