-- 대출 원장과 상환 스케줄. LOAN 사용자로 접속해 실행한다.
CREATE SEQUENCE loan_no_seq START WITH 1 NOCACHE;

CREATE TABLE loan_account (
  loan_no          VARCHAR2(14)  NOT NULL,
  customer_no      VARCHAR2(10)  NOT NULL,
  repay_method     VARCHAR2(20)  NOT NULL,
  loan_amount      NUMBER(15)    NOT NULL,
  balance          NUMBER(15)    NOT NULL,
  annual_rate      NUMBER(7,5)   NOT NULL,
  term_months      NUMBER(3)     NOT NULL,
  loan_date        DATE          NOT NULL,
  maturity_date    DATE          NOT NULL,
  repay_account_no VARCHAR2(20),
  status           VARCHAR2(10)  DEFAULT 'ACTIVE' NOT NULL,
  created_at       TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_loan_account PRIMARY KEY (loan_no),
  CONSTRAINT ck_loan_method CHECK (repay_method IN ('BULLET', 'EQUAL_PRINCIPAL', 'EQUAL_PAYMENT')),
  CONSTRAINT ck_loan_amount CHECK (loan_amount > 0 AND balance BETWEEN 0 AND loan_amount),
  CONSTRAINT ck_loan_status CHECK (status IN ('ACTIVE', 'CLOSED'))
);

CREATE TABLE loan_schedule (
  loan_no         VARCHAR2(14)  NOT NULL,
  seq             NUMBER(3)     NOT NULL,
  due_date        DATE          NOT NULL,
  principal       NUMBER(15)    NOT NULL,
  interest        NUMBER(15)    NOT NULL,
  payment         NUMBER(15)    NOT NULL,
  balance_after   NUMBER(15)    NOT NULL,
  paid_principal  NUMBER(15)    DEFAULT 0 NOT NULL,
  paid_interest   NUMBER(15)    DEFAULT 0 NOT NULL,
  status          VARCHAR2(10)  DEFAULT 'DUE' NOT NULL,
  CONSTRAINT pk_loan_schedule PRIMARY KEY (loan_no, seq),
  CONSTRAINT fk_schedule_loan FOREIGN KEY (loan_no) REFERENCES loan_account (loan_no),
  CONSTRAINT ck_schedule_payment CHECK (payment = principal + interest),
  CONSTRAINT ck_schedule_status CHECK (status IN ('DUE', 'PARTIAL', 'PAID'))
);
