-- 여신 마감 작업 상태, 연체 판정, 대사 결과. LOAN 사용자로 실행한다.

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

-- 연체 판정 결과. 상환일까지 다 갚지 못한 회차다. 다시 판정하면 그 영업일의 행을 지우고 새로 쓴다.
CREATE TABLE loan_delinquency (
  biz_date  DATE          NOT NULL,
  loan_no   VARCHAR2(14)  NOT NULL,
  seq       NUMBER(3)     NOT NULL,
  due_date  DATE          NOT NULL,
  unpaid    NUMBER(15)    NOT NULL,
  CONSTRAINT pk_loan_delinquency PRIMARY KEY (biz_date, loan_no, seq)
);

-- 자동이체 대사 결과. 참조 번호마다 여신 충당 금액과 수신 출금 금액을 나란히 둔다.
CREATE TABLE loan_recon (
  biz_date        DATE          NOT NULL,
  ref_no          VARCHAR2(60)  NOT NULL,
  loan_amount     NUMBER(15),
  deposit_amount  NUMBER(15),
  result          VARCHAR2(20)  NOT NULL,
  CONSTRAINT pk_loan_recon PRIMARY KEY (biz_date, ref_no),
  CONSTRAINT ck_loan_recon_result CHECK (result IN ('MATCH', 'LOAN_ONLY', 'DEPOSIT_ONLY', 'AMOUNT_DIFF'))
);
