-- 대출 상환 내역. LOAN 사용자로 접속해 실행한다.
CREATE SEQUENCE repayment_seq START WITH 1 NOCACHE;

CREATE TABLE loan_repayment (
  repay_id       NUMBER(12)    NOT NULL,
  loan_no        VARCHAR2(14)  NOT NULL,
  seq            NUMBER(3)     NOT NULL,
  repay_date     DATE          NOT NULL,
  interest       NUMBER(15)    NOT NULL,
  principal      NUMBER(15)    NOT NULL,
  account_no     VARCHAR2(20)  NOT NULL,
  deposit_tx_id  NUMBER(12)    NOT NULL,
  created_at     TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_loan_repayment PRIMARY KEY (repay_id),
  CONSTRAINT fk_repayment_schedule FOREIGN KEY (loan_no, seq) REFERENCES loan_schedule (loan_no, seq)
);
