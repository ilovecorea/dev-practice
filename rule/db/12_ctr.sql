-- 현금 거래, 고액현금거래 보고 대상, 내부 기준을 담는 테이블
-- 금융 업무 규정 실습 4편 "테이블 만들기" 절에서 쓴다.
-- RULEBOOK 계정으로 실행한다.
-- 현금 거래. party_key는 거래자, direction은 금융회사가 현금을 받았는지(영수) 내주었는지(지급)다.
-- exclude_code가 있는 거래는 합산에서 뺀다
CREATE TABLE cash_tx (
  tx_id       NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  party_key   VARCHAR2(64)  NOT NULL,
  branch_code VARCHAR2(10)  NOT NULL,
  tx_date     DATE          NOT NULL,
  direction   VARCHAR2(10)  NOT NULL
              CONSTRAINT ck_cash_tx_direction CHECK (direction IN ('영수', '지급')),
  amount      NUMBER(18)    NOT NULL CONSTRAINT ck_cash_tx_amount CHECK (amount > 0),
  exclude_code VARCHAR2(20),
  -- 금액 조건이 붙은 제외 사유는 100만원 이하에만 붙일 수 있다
  CONSTRAINT ck_cash_tx_small CHECK (exclude_code NOT IN ('REMIT_1M', 'FX_1M', 'PREPAID') OR amount <= 1000000)
);

-- 합산에서 제외하는 금액의 종류와 근거
CREATE TABLE ctr_exclude_rule (
  exclude_code VARCHAR2(20)  PRIMARY KEY,
  exclude_name VARCHAR2(100) NOT NULL,
  basis        VARCHAR2(100) NOT NULL
);

-- cash_tx를 ctr_exclude_rule보다 먼저 만들었으므로 외래 키는 따로 더한다
ALTER TABLE cash_tx ADD CONSTRAINT fk_cash_tx_exclude
  FOREIGN KEY (exclude_code) REFERENCES ctr_exclude_rule (exclude_code);

-- 고액현금거래 보고 대상. 거래자, 거래일, 지급과 영수 구분마다 한 건만 기록한다(uq_ctr_report).
-- threshold에는 판정에 쓴 기준금액을, due_date에는 보고 기한을 함께 남긴다
CREATE TABLE ctr_report (
  report_id  NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  party_key  VARCHAR2(64)  NOT NULL,
  tx_date    DATE          NOT NULL,
  direction  VARCHAR2(10)  NOT NULL,
  total      NUMBER(18)    NOT NULL,
  threshold  NUMBER(18)    NOT NULL,
  due_date   DATE          NOT NULL,
  status     VARCHAR2(10)  DEFAULT '작성' NOT NULL
             CONSTRAINT ck_ctr_report_status CHECK (status IN ('작성', '보고')),
  CONSTRAINT uq_ctr_report UNIQUE (party_key, tx_date, direction)
);

-- 분할거래 검토 기준과 보고 기한 일수. basis에 법령에서 온 값인지 내부 기준인지 적는다
CREATE TABLE aml_policy (
  policy_code  VARCHAR2(30)  PRIMARY KEY,
  policy_value NUMBER(10)    NOT NULL,
  basis        VARCHAR2(100) NOT NULL
);
