-- 의심거래 탐지 규칙, 계좌 거래, 의심거래 검토 건을 담는 테이블
-- 금융 업무 규정 실습 5편 "테이블 만들기" 절에서 쓴다.
-- RULEBOOK 계정으로 실행한다.
-- 탐지 규칙. param1, param2는 규칙마다 뜻이 다른 수치이고, use_yn이 Y인 규칙만 적용한다
CREATE TABLE str_rule (
  rule_code  VARCHAR2(20)  PRIMARY KEY,
  rule_name  VARCHAR2(100) NOT NULL,
  basis      VARCHAR2(100) NOT NULL,
  param1     NUMBER,
  param2     NUMBER,
  use_yn     CHAR(1)       DEFAULT 'Y' NOT NULL CONSTRAINT ck_str_rule_use CHECK (use_yn IN ('Y', 'N'))
);

-- 계좌 거래. balance_after는 거래한 뒤의 잔액이다
CREATE TABLE acct_tx (
  tx_id         NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  acct_no       VARCHAR2(20) NOT NULL,
  party_key     VARCHAR2(64) NOT NULL,
  tx_date       DATE         NOT NULL,
  tx_type       VARCHAR2(10) NOT NULL CONSTRAINT ck_acct_tx_type CHECK (tx_type IN ('입금', '출금')),
  amount        NUMBER(18)   NOT NULL CONSTRAINT ck_acct_tx_amount CHECK (amount > 0),
  balance_after NUMBER(18)   NOT NULL
);

-- 의심거래 검토 건. 상태는 탐지, 분석, 보고 또는 종결 순서로 바뀐다.
-- writer와 analysis는 분석 단계에서, reviewer와 reason, decided_at은 판단 단계에서 넣는다.
-- 같은 거래자, 규칙, 탐지 기준일로는 한 건만 만든다(uq_str_case)
CREATE TABLE str_case (
  case_id     NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  party_key   VARCHAR2(64)   NOT NULL,
  acct_no     VARCHAR2(20),
  rule_code   VARCHAR2(20)   NOT NULL REFERENCES str_rule (rule_code),
  detected_on DATE           NOT NULL,
  detail      VARCHAR2(200)  NOT NULL,
  status      VARCHAR2(10)   DEFAULT '탐지' NOT NULL
              CONSTRAINT ck_str_case_status CHECK (status IN ('탐지', '분석', '보고', '종결')),
  writer      VARCHAR2(20),
  analysis    VARCHAR2(1000),
  reviewer    VARCHAR2(20),
  reason      VARCHAR2(1000),
  decided_at  TIMESTAMP,
  CONSTRAINT uq_str_case UNIQUE (party_key, rule_code, detected_on),
  -- 분석 단계부터는 보고서 작성자와 분석 의견이 있어야 한다(업무규정 제77조제3항)
  CONSTRAINT ck_str_case_writer CHECK (status = '탐지' OR (writer IS NOT NULL AND analysis IS NOT NULL)),
  -- 보고하거나 종결하려면 판단자, 판단 근거, 판단 시각이 있어야 한다(법 제4조제3항, 업무규정 제77조제3항)
  CONSTRAINT ck_str_case_decided CHECK (status NOT IN ('보고', '종결')
              OR (reviewer IS NOT NULL AND reason IS NOT NULL AND decided_at IS NOT NULL)),
  -- 판단자(보고 여부 검토자, 보고책임자)는 보고서 작성자가 될 수 없다(업무규정 제82조제2항)
  CONSTRAINT ck_str_case_separation CHECK (reviewer IS NULL OR reviewer <> writer)
);

-- 창구 직원이 조회하는 계좌 거래 화면용 뷰. 의심거래 검토 건(str_case)은 넣지 않는다(법 제4조제6항).
CREATE VIEW v_teller_tx AS
SELECT acct_no, tx_date, tx_type, amount, balance_after
  FROM acct_tx;
