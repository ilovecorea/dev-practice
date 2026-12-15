-- 기한의 이익 상실과 상계. LOAN 사용자로 접속해 실행한다.
ALTER TABLE loan_account DROP CONSTRAINT ck_loan_status;
ALTER TABLE loan_account MODIFY (status VARCHAR2(12));
ALTER TABLE loan_account ADD (
  accel_date DATE,
  CONSTRAINT ck_loan_status CHECK (status IN ('ACTIVE', 'ACCELERATED', 'CLOSED'))
);

ALTER TABLE loan_repayment ADD (late_charge NUMBER(15) DEFAULT 0 NOT NULL);

-- 채무자에게 보낸 통지. ACCEL은 기한의 이익 상실 예고, HOLD는 지급정지 사실, SETOFF는 상계 통지다.
CREATE SEQUENCE notice_seq START WITH 1 NOCACHE;

CREATE TABLE loan_notice (
  notice_id       NUMBER(12)    NOT NULL,
  loan_no         VARCHAR2(14)  NOT NULL,
  notice_type     VARCHAR2(10)  NOT NULL,
  sent_date       DATE          NOT NULL,
  effective_date  DATE,
  content         VARCHAR2(400) NOT NULL,
  created_at      TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_loan_notice PRIMARY KEY (notice_id),
  CONSTRAINT fk_notice_loan FOREIGN KEY (loan_no) REFERENCES loan_account (loan_no),
  CONSTRAINT ck_notice_type CHECK (notice_type IN ('ACCEL', 'HOLD', 'SETOFF'))
);

-- 상계에 쓴 예금. 계좌마다 한 행이고, 수신 쪽 지급정지 번호와 거래 번호로 대사한다.
CREATE SEQUENCE setoff_seq START WITH 1 NOCACHE;

CREATE TABLE loan_setoff (
  setoff_id      NUMBER(12)    NOT NULL,
  loan_no        VARCHAR2(14)  NOT NULL,
  account_no     VARCHAR2(20)  NOT NULL,
  hold_id        NUMBER(12)    NOT NULL,
  arrival_date   DATE          NOT NULL,
  amount         NUMBER(15)    NOT NULL,
  deposit_tx_id  NUMBER(12),
  surplus        NUMBER(15)    DEFAULT 0 NOT NULL,
  surplus_tx_id  NUMBER(12),
  created_at     TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_loan_setoff PRIMARY KEY (setoff_id),
  CONSTRAINT fk_setoff_loan FOREIGN KEY (loan_no) REFERENCES loan_account (loan_no)
);
