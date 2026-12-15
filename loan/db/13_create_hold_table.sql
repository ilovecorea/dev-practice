-- 상계에 앞선 지급정지 내역. DEPOSIT 사용자로 접속해 실행한다.
CREATE SEQUENCE hold_seq START WITH 1 NOCACHE;

CREATE TABLE deposit_hold (
  hold_id      NUMBER(12)    NOT NULL,
  account_no   VARCHAR2(20)  NOT NULL,
  reason       VARCHAR2(10)  NOT NULL,
  ref_no       VARCHAR2(40)  NOT NULL,
  status       VARCHAR2(10)  DEFAULT 'ACTIVE' NOT NULL,
  created_at   TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  closed_at    TIMESTAMP,
  CONSTRAINT pk_deposit_hold PRIMARY KEY (hold_id),
  CONSTRAINT fk_hold_account FOREIGN KEY (account_no) REFERENCES deposit_account (account_no),
  CONSTRAINT ck_hold_reason CHECK (reason IN ('SETOFF')),
  CONSTRAINT ck_hold_status CHECK (status IN ('ACTIVE', 'RELEASED', 'EXECUTED'))
);

-- 한 계좌에는 효력이 있는 지급정지를 하나만 허용한다.
CREATE UNIQUE INDEX ux_hold_active ON deposit_hold (CASE WHEN status = 'ACTIVE' THEN account_no END);
