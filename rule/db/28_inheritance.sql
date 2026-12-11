-- 사망 통보, 상속인, 상속예금 지급을 담는 테이블. 6편의 dep_account, acct_restriction 에 이어서 만든다
-- 금융 업무 규정 실습 7편 "테이블과 뷰 만들기" 절에서 쓴다. 6편의 24번을 실행한 뒤 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 사망 통보. 예금주 한 명에 한 건만 받는다(uq_inherit_case_owner).
-- 사망일은 통보일보다 늦을 수 없다
CREATE TABLE inherit_case (
  case_id     NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  owner_key   VARCHAR2(64) NOT NULL CONSTRAINT uq_inherit_case_owner UNIQUE,
  death_date  DATE         NOT NULL,
  reported_on DATE         NOT NULL,
  CONSTRAINT ck_inherit_case_date CHECK (death_date <= reported_on)
);

-- 사망 통보를 받은 날의 계좌별 잔액. 상속분은 이 금액으로 계산한다
CREATE TABLE inherit_case_acct (
  case_id           NUMBER       NOT NULL REFERENCES inherit_case (case_id),
  acct_no           VARCHAR2(20) NOT NULL REFERENCES dep_account (acct_no),
  balance_at_report NUMBER(18)   NOT NULL,
  PRIMARY KEY (case_id, acct_no)
);

-- 상속인과 법정상속분(share_num / share_den). 상속을 포기한 상속인도 행으로 남긴다
CREATE TABLE inherit_heir (
  case_id     NUMBER        NOT NULL REFERENCES inherit_case (case_id),
  heir_key    VARCHAR2(64)  NOT NULL,
  relation    VARCHAR2(20)  NOT NULL
              CONSTRAINT ck_inherit_heir_relation CHECK (relation IN ('배우자', '직계비속', '직계존속', '형제자매')),
  renounced   CHAR(1)       DEFAULT 'N' NOT NULL CONSTRAINT ck_inherit_heir_renounced CHECK (renounced IN ('Y', 'N')),
  renounce_doc VARCHAR2(200),
  share_num   NUMBER,
  share_den   NUMBER,
  PRIMARY KEY (case_id, heir_key),
  -- 상속을 포기한 상속인은 법원의 상속포기 결정문이 있어야 한다(민법 제1041조)
  CONSTRAINT ck_inherit_heir_renounce CHECK (renounced = 'N' OR renounce_doc IS NOT NULL)
);

-- 금융회사가 정하는 상속예금 지급 기준. 소액 인출 간소화 한도는 금융회사마다 다르다
CREATE TABLE bank_policy (
  policy_code VARCHAR2(30)  PRIMARY KEY,
  amount      NUMBER(18)    NOT NULL,
  basis       VARCHAR2(200) NOT NULL
);

-- 상속예금 지급 기록. 지급 방식(method)과 확인한 서류(doc)를 함께 남긴다
CREATE TABLE inherit_payment (
  pay_id   NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  case_id  NUMBER        NOT NULL REFERENCES inherit_case (case_id),
  acct_no  VARCHAR2(20)  NOT NULL REFERENCES dep_account (acct_no),
  heir_key VARCHAR2(64),
  method   VARCHAR2(20)  NOT NULL
           CONSTRAINT ck_inherit_payment_method CHECK (method IN ('전원청구', '법정상속분', '간소화')),
  amount   NUMBER(18)    NOT NULL CONSTRAINT ck_inherit_payment_amount CHECK (amount > 0),
  doc      VARCHAR2(200) NOT NULL,
  paid_on  DATE          NOT NULL,
  -- 전원청구는 상속인 전원에게 함께 지급하고, 나머지 방식은 받는 상속인이 있어야 한다
  CONSTRAINT ck_inherit_payment_heir CHECK (
    (method = '전원청구' AND heir_key IS NULL) OR (method <> '전원청구' AND heir_key IS NOT NULL))
);

-- 상속예금 지급에 쓸 수 있는 금액. 사망 통보에 따른 거래정지(DEATH)는 빼고 다른 제한만 반영한다
-- 사망한 예금주의 계좌에 압류나 질권이 함께 있으면 그 금액은 상속인에게도 지급하지 않는다
CREATE OR REPLACE VIEW v_inherit_payable AS
SELECT a.acct_no, a.balance,
       CASE WHEN MAX(CASE WHEN t.scope = '전부' AND r.type_code <> 'DEATH' THEN 1 ELSE 0 END) = 1 THEN 0
            ELSE GREATEST(a.balance - NVL(SUM(CASE WHEN t.scope = '금액' THEN r.amount END), 0), 0)
       END AS payable
  FROM dep_account a
  LEFT JOIN acct_restriction r ON r.acct_no = a.acct_no AND r.status = '유효'
  LEFT JOIN restriction_type t ON t.type_code = r.type_code
 GROUP BY a.acct_no, a.balance;

-- 상속인별, 계좌별 법정상속분과 이미 지급한 금액. 원 단위 미만은 버린다
-- 상속분은 지급할 때의 잔액이 아니라 사망 통보일의 잔액(balance_at_report)으로 계산한다
CREATE OR REPLACE VIEW v_heir_share AS
SELECT h.case_id, c.acct_no, h.heir_key, h.relation, h.renounced,
       h.share_num, h.share_den,
       CASE WHEN h.renounced = 'Y' THEN 0
            ELSE FLOOR(c.balance_at_report * h.share_num / h.share_den) END AS share_amt,
       NVL((SELECT SUM(p.amount) FROM inherit_payment p
             WHERE p.case_id = h.case_id AND p.acct_no = c.acct_no AND p.heir_key = h.heir_key), 0) AS paid
  FROM inherit_heir h
  JOIN inherit_case_acct c ON c.case_id = h.case_id;
