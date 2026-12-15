-- 수신 마감 작업 상태, 잔액 확정, 일괄 입금. DEPOSIT 사용자로 실행한다.

-- 마감 작업 상태. 영업일과 작업 이름마다 한 행이고, 다시 실행하면 같은 행을 고친다.
CREATE TABLE closing_job (
  biz_date    DATE          NOT NULL,
  job_id      VARCHAR2(20)  NOT NULL,
  status      VARCHAR2(10)  NOT NULL,
  message     VARCHAR2(200),
  started_at  TIMESTAMP,
  ended_at    TIMESTAMP,
  CONSTRAINT pk_closing_job PRIMARY KEY (biz_date, job_id),
  CONSTRAINT ck_closing_job_status CHECK (status IN ('RUNNING', 'DONE', 'FAILED'))
);

-- 잔액 확정. 그 영업일에 확정한 마지막 거래 번호를 남긴다.
-- 앞 영업일의 마지막 거래 번호 다음부터 이 번호까지가 그 영업일의 거래다.
CREATE TABLE deposit_close (
  biz_date     DATE        NOT NULL,
  last_tx_id   NUMBER(12)  NOT NULL,
  closed_at    TIMESTAMP   DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_deposit_close PRIMARY KEY (biz_date)
);

-- 확정 잔액. 이자 적수는 이 잔액으로 계산한다.
CREATE TABLE deposit_daily_balance (
  biz_date    DATE          NOT NULL,
  account_no  VARCHAR2(20)  NOT NULL,
  balance     NUMBER(15)    NOT NULL,
  CONSTRAINT pk_deposit_daily_balance PRIMARY KEY (biz_date, account_no)
);

-- 일괄 입금(급여 이체 파일). 행마다 참조 번호가 있어 다시 처리해도 한 번만 입금된다.
CREATE TABLE deposit_bulk_credit (
  biz_date    DATE          NOT NULL,
  line_no     NUMBER(6)     NOT NULL,
  account_no  VARCHAR2(20)  NOT NULL,
  amount      NUMBER(15)    NOT NULL,
  ref_no      VARCHAR2(40)  NOT NULL,
  tx_id       NUMBER(12),
  CONSTRAINT pk_deposit_bulk_credit PRIMARY KEY (biz_date, line_no)
);
