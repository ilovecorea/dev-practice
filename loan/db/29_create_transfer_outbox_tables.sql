-- 출금 요청 기록과 아웃박스. LOAN 사용자로 실행한다.
CREATE SEQUENCE transfer_seq START WITH 1 NOCACHE;
CREATE SEQUENCE outbox_seq START WITH 1 NOCACHE;

-- 수신 시스템에 보낸 출금 요청. 응답을 받지 못하면 UNKNOWN으로 두고 결과를 확인한다.
CREATE TABLE loan_transfer (
  ref_no         VARCHAR2(40)  NOT NULL,
  loan_no        VARCHAR2(14)  NOT NULL,
  seq            NUMBER(3)     NOT NULL,
  account_no     VARCHAR2(20)  NOT NULL,
  amount         NUMBER(15)    NOT NULL,
  status         VARCHAR2(10)  NOT NULL,
  deposit_tx_id  NUMBER(12),
  message        VARCHAR2(200),
  created_at     TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  updated_at     TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_loan_transfer PRIMARY KEY (ref_no),
  CONSTRAINT ck_transfer_status CHECK (status IN ('REQUESTED', 'DONE', 'UNKNOWN', 'FAILED'))
);

-- 여신 원장과 같은 트랜잭션으로 기록하고, 아웃박스 전달 작업(relay)이 나중에 수신 시스템에 보낸다.
CREATE TABLE loan_outbox (
  event_id       NUMBER(12)    NOT NULL,
  event_type     VARCHAR2(20)  NOT NULL,
  loan_no        VARCHAR2(14)  NOT NULL,
  payload        VARCHAR2(400) NOT NULL,
  status         VARCHAR2(10)  DEFAULT 'NEW' NOT NULL,
  attempts       NUMBER(3)     DEFAULT 0 NOT NULL,
  last_error     VARCHAR2(200),
  created_at     TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  sent_at        TIMESTAMP,
  CONSTRAINT pk_loan_outbox PRIMARY KEY (event_id),
  CONSTRAINT ck_outbox_status CHECK (status IN ('NEW', 'SENT'))
);

-- 질권 해제 이벤트를 보내기 전까지 담보는 RELEASING으로 둔다.
ALTER TABLE loan_collateral DROP CONSTRAINT ck_collateral_status;
ALTER TABLE loan_collateral ADD CONSTRAINT ck_collateral_status
  CHECK (status IN ('ACTIVE', 'RELEASING', 'RELEASED', 'EXECUTED'));
