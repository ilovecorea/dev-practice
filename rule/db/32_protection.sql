-- 예금보험 보호 대상 상품, 보호 한도, 고객 계좌와 대출, 휴면예금 통지와 출연을 담는 테이블
-- 금융 업무 규정 실습 8편 "테이블과 뷰 만들기" 절에서 쓴다. 앞 편의 테이블과 관계없이 따로 만든다.
-- RULEBOOK 계정으로 실행한다.
-- 한도 적용 구분별 보호 한도와 근거
CREATE TABLE protect_limit (
  limit_group VARCHAR2(20)  PRIMARY KEY,
  limit_amt   NUMBER(18)    NOT NULL,
  basis       VARCHAR2(200) NOT NULL
);

-- 상품별 보호 여부와 한도 적용 구분
CREATE TABLE protect_product (
  product_code VARCHAR2(20)  PRIMARY KEY,
  product_name VARCHAR2(100) NOT NULL,
  protected    CHAR(1)       NOT NULL CONSTRAINT ck_protect_product_protected CHECK (protected IN ('Y', 'N')),
  limit_group  VARCHAR2(20)  REFERENCES protect_limit (limit_group),
  basis        VARCHAR2(200) NOT NULL,
  -- 보호 대상 상품은 한도 적용 구분이 있어야 하고, 보호 대상이 아닌 상품은 구분이 없다
  CONSTRAINT ck_protect_product_group CHECK (
    (protected = 'Y' AND limit_group IS NOT NULL) OR (protected = 'N' AND limit_group IS NULL))
);

-- 고객 계좌. 원금과 이자를 따로 두고, 소멸시효 계산에 쓸 마지막 거래일과 만기일을 둔다.
-- 상태는 정상, 휴면(소멸시효 완성), 출연(휴면계정에 출연) 가운데 하나다
CREATE TABLE prot_account (
  acct_no       VARCHAR2(20) PRIMARY KEY,
  cust_key      VARCHAR2(64) NOT NULL,
  product_code  VARCHAR2(20) NOT NULL REFERENCES protect_product (product_code),
  principal     NUMBER(18)   NOT NULL CONSTRAINT ck_prot_account_principal CHECK (principal >= 0),
  interest      NUMBER(18)   DEFAULT 0 NOT NULL,
  last_txn_date DATE         NOT NULL,
  maturity_date DATE,
  status        VARCHAR2(10) DEFAULT '정상' NOT NULL
                CONSTRAINT ck_prot_account_status CHECK (status IN ('정상', '휴면', '출연'))
);

-- 고객의 대출. 보호 금액을 계산할 때 일반 구분의 예금 합계에서 뺀다
CREATE TABLE prot_loan (
  loan_no  VARCHAR2(20) PRIMARY KEY,
  cust_key VARCHAR2(64) NOT NULL,
  amount   NUMBER(18)   NOT NULL CONSTRAINT ck_prot_loan_amount CHECK (amount > 0)
);

-- 원권리자에게 통지한 기록. 통지 방법은 우편, 팩스, 컴퓨터통신 세 가지로 제한한다
CREATE TABLE dormant_notice (
  acct_no     VARCHAR2(20) NOT NULL REFERENCES prot_account (acct_no),
  notified_on DATE         NOT NULL,
  method      VARCHAR2(20) NOT NULL CONSTRAINT ck_dormant_notice_method CHECK (method IN ('우편', '팩스', '컴퓨터통신')),
  PRIMARY KEY (acct_no, notified_on)
);

-- 휴면계정 출연 기록. 계좌번호가 기본 키이므로 한 계좌는 한 번만 출연할 수 있다
CREATE TABLE dormant_contribution (
  acct_no        VARCHAR2(20) PRIMARY KEY REFERENCES prot_account (acct_no),
  amount         NUMBER(18)   NOT NULL,
  notified_on    DATE,
  contributed_on DATE         NOT NULL,
  -- 30만원 이상은 출연하기 1개월 전에 원권리자에게 통지해야 한다(서민금융법 제44조제1항, 시행령 제41조제1항)
  CONSTRAINT ck_dormant_contribution_notice CHECK (
    amount < 300000 OR (notified_on IS NOT NULL AND notified_on <= ADD_MONTHS(contributed_on, -1)))
);

-- 고객별, 한도 적용 구분별 보호 금액. 휴면계정에 출연한 계좌는 빼고, 대출은 일반 구분에서 뺀다
-- 보호 금액은 예금 합계에서 대출을 뺀 금액과 한도 가운데 작은 쪽이다. 대출이 더 많으면 0으로 둔다
CREATE OR REPLACE VIEW v_protection AS
SELECT d.cust_key, d.limit_group, d.deposit_sum,
       CASE WHEN d.limit_group = '일반' THEN NVL(l.loan_sum, 0) ELSE 0 END AS debt_sum,
       LEAST(GREATEST(d.deposit_sum - CASE WHEN d.limit_group = '일반' THEN NVL(l.loan_sum, 0) ELSE 0 END, 0),
             pl.limit_amt) AS protected_amt
  FROM (SELECT a.cust_key, p.limit_group, SUM(a.principal + a.interest) AS deposit_sum
          FROM prot_account a JOIN protect_product p ON p.product_code = a.product_code
         WHERE p.protected = 'Y' AND a.status <> '출연'
         GROUP BY a.cust_key, p.limit_group) d
  JOIN protect_limit pl ON pl.limit_group = d.limit_group
  LEFT JOIN (SELECT cust_key, SUM(amount) AS loan_sum FROM prot_loan GROUP BY cust_key) l
    ON l.cust_key = d.cust_key;

-- 소멸시효가 완성된 정상 계좌. 기산일은 정기예금이면 만기일, 아니면 마지막 거래일로 둔다
-- 소멸시효 5년은 기산일에 60개월을 더해 계산하고, 2026년 12월 9일 기준으로 완성되었는지 본다.
-- 원금과 이자의 합계가 30만원 이상이면 출연 전에 통지가 필요하다(notice_required)
CREATE OR REPLACE VIEW v_dormant AS
SELECT a.acct_no, a.cust_key, a.product_code, a.principal + a.interest AS amount,
       NVL(a.maturity_date, a.last_txn_date) AS start_date,
       ADD_MONTHS(NVL(a.maturity_date, a.last_txn_date), 60) AS expire_date,
       CASE WHEN a.principal + a.interest >= 300000 THEN 'Y' ELSE 'N' END AS notice_required
  FROM prot_account a
 WHERE a.status = '정상'
   AND ADD_MONTHS(NVL(a.maturity_date, a.last_txn_date), 60) <= DATE '2026-12-09';
