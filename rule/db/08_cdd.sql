-- 고객확인 기준(위험 요소, 확인 항목, 내부 기준)과 고객확인 기록을 담는 테이블
-- 금융 업무 규정 실습 3편 "테이블 만들기" 절에서 쓴다. 2편의 04번으로 customer, account를 만든 뒤 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 위험 요소(국가, 고객유형, 상품)별 위험 수준과 근거
CREATE TABLE cdd_factor (
  factor_type VARCHAR2(20)  NOT NULL
              CONSTRAINT ck_cdd_factor_type CHECK (factor_type IN ('국가', '고객유형', '상품')),
  factor_code VARCHAR2(20)  NOT NULL,
  factor_name VARCHAR2(100) NOT NULL,
  risk_level  VARCHAR2(10)  NOT NULL
              CONSTRAINT ck_cdd_factor_level CHECK (risk_level IN ('높음', '보통', '낮음')),
  basis       VARCHAR2(100) NOT NULL,
  CONSTRAINT pk_cdd_factor PRIMARY KEY (factor_type, factor_code)
);

-- 위험등급별로 확인해야 하는 항목과 근거
CREATE TABLE cdd_item_rule (
  risk_grade VARCHAR2(10)  NOT NULL
             CONSTRAINT ck_cdd_item_rule_grade CHECK (risk_grade IN ('높음', '보통', '낮음')),
  item_code  VARCHAR2(20)  NOT NULL,
  item_name  VARCHAR2(100) NOT NULL,
  basis      VARCHAR2(100) NOT NULL,
  CONSTRAINT pk_cdd_item_rule PRIMARY KEY (risk_grade, item_code)
);

-- 금융회사가 정하는 내부 기준. 위험등급별 재확인 주기(개월)를 넣는다
CREATE TABLE cdd_policy (
  policy_code  VARCHAR2(30)  PRIMARY KEY,
  policy_value NUMBER(10)    NOT NULL,
  basis        VARCHAR2(100) NOT NULL
);

-- 고객확인 기록. 결과는 완료 또는 거절이고, 거절이면 사유(reason)를 남긴다.
-- next_review는 다음 고객확인일이고, 거절이면 비워 둔다.
-- UNIQUE (cdd_id, cust_no, result)는 account에서 복합 외래 키로 참조할 수 있게 둔다
CREATE TABLE cdd_record (
  cdd_id       NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  cust_no      VARCHAR2(10)  NOT NULL REFERENCES customer (cust_no),
  country_code VARCHAR2(20)  NOT NULL,
  cust_class   VARCHAR2(20)  NOT NULL,
  product_code VARCHAR2(20)  NOT NULL,
  risk_grade   VARCHAR2(10)  NOT NULL
               CONSTRAINT ck_cdd_record_grade CHECK (risk_grade IN ('높음', '보통', '낮음')),
  assessed_on  DATE          NOT NULL,
  next_review  DATE,
  result       VARCHAR2(10)  NOT NULL
               CONSTRAINT ck_cdd_record_result CHECK (result IN ('완료', '거절')),
  reason       VARCHAR2(200),
  CONSTRAINT uq_cdd_record_result UNIQUE (cdd_id, cust_no, result)
);

-- 고객확인 때 고객이 제공한 항목의 값
CREATE TABLE cdd_item_value (
  cdd_id     NUMBER        NOT NULL REFERENCES cdd_record (cdd_id),
  item_code  VARCHAR2(20)  NOT NULL,
  item_value VARCHAR2(200) NOT NULL,
  CONSTRAINT pk_cdd_item_value PRIMARY KEY (cdd_id, item_code)
);

-- 계좌에 고객확인 기록을 연결한다. cdd_result에는 완료만 넣을 수 있고,
-- 외래 키가 cdd_record의 (cdd_id, cust_no, result)를 참조하므로 결과가 거절인 기록으로는 계좌를 개설할 수 없다.
-- cdd_id와 cdd_result가 모두 비어 있는 행은 고객확인 기록 없이 개설된 기존 계좌다
ALTER TABLE account ADD (
  cdd_id     NUMBER,
  cdd_result VARCHAR2(10),
  CONSTRAINT ck_account_cdd CHECK ((cdd_id IS NULL AND cdd_result IS NULL)
                                   OR (cdd_id IS NOT NULL AND cdd_result = '완료')),
  CONSTRAINT fk_account_cdd FOREIGN KEY (cdd_id, cust_no, cdd_result)
             REFERENCES cdd_record (cdd_id, cust_no, result)
);

-- 일회성 금융거래. 10번의 7일 합산(연결거래) 조회에 쓴다
CREATE TABLE onetime_tx (
  tx_id     NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  party_key VARCHAR2(64)  NOT NULL,
  tx_date   DATE          NOT NULL,
  tx_kind   VARCHAR2(30)  NOT NULL,
  amount    NUMBER(18)    NOT NULL
);
