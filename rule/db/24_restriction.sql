-- 계좌 제한의 종류, 예금 계좌, 계좌에 건 제한을 담는 테이블
-- 금융 업무 규정 실습 6편 "테이블, 트리거, 뷰 만들기" 절에서 쓴다. 7편의 상속예금 실습도 이 테이블과 뷰를 쓴다.
-- RULEBOOK 계정으로 실행한다. 먼저 23번으로 트리거 생성 권한을 부여해 둔다.
-- 계좌 제한의 종류. basis는 제한의 근거, release_basis는 해제의 근거다
CREATE TABLE restriction_type (
  type_code     VARCHAR2(20)  PRIMARY KEY,
  type_name     VARCHAR2(100) NOT NULL,
  -- 전부: 계좌 전부의 지급을 막는다. 금액: 정해진 금액만큼 지급을 막는다
  scope         VARCHAR2(10)  NOT NULL CONSTRAINT ck_restriction_type_scope CHECK (scope IN ('전부', '금액')),
  basis         VARCHAR2(200) NOT NULL,
  release_basis VARCHAR2(200) NOT NULL,
  releaser      VARCHAR2(100) NOT NULL
);

-- 예금 계좌. product(입출금, 거치식)에 따라 질권설정을 할 수 있는지가 달라진다
CREATE TABLE dep_account (
  acct_no   VARCHAR2(20) PRIMARY KEY,
  owner_key VARCHAR2(64) NOT NULL,
  product   VARCHAR2(20) NOT NULL CONSTRAINT ck_dep_account_product CHECK (product IN ('입출금', '거치식')),
  balance   NUMBER(18)   NOT NULL CONSTRAINT ck_dep_account_balance CHECK (balance >= 0)
);

-- 계좌에 건 제한. 해제해도 행을 지우지 않고 상태를 해제로 바꾼 뒤 해제일과 근거 문서를 남긴다.
-- amount는 금액 제한에만 적고, ref_no에는 제한의 근거가 된 문서나 사건 번호를 적는다
CREATE TABLE acct_restriction (
  restr_id    NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  acct_no     VARCHAR2(20)  NOT NULL REFERENCES dep_account (acct_no),
  type_code   VARCHAR2(20)  NOT NULL REFERENCES restriction_type (type_code),
  amount      NUMBER(18),
  ref_no      VARCHAR2(100) NOT NULL,
  reg_date    DATE          NOT NULL,
  status      VARCHAR2(10)  DEFAULT '유효' NOT NULL
              CONSTRAINT ck_acct_restriction_status CHECK (status IN ('유효', '해제')),
  released_on DATE,
  release_doc VARCHAR2(200),
  CONSTRAINT ck_acct_restriction_amount CHECK (amount IS NULL OR amount > 0),
  -- 해제하려면 해제일과 해제 근거 문서가 있어야 한다
  CONSTRAINT ck_acct_restriction_release CHECK (status = '유효' OR (released_on IS NOT NULL AND release_doc IS NOT NULL))
);

-- 제한을 등록할 때 종류별 조건을 검사한다. INSERT ... VALUES 로 한 건씩 등록한다고 가정한다
-- 검사하는 조건은 세 가지다. 범위(전부, 금액)와 금액이 맞는지, 입출금 계좌에 질권을 설정하지 않는지,
-- 전기통신금융사기 지급정지 중인 계좌에 압류나 질권을 등록하지 않는지다.
-- 트리거에서 자기 테이블(acct_restriction)을 읽으므로 INSERT ... SELECT 로 넣으면 ORA-04091 이 발생한다
CREATE OR REPLACE TRIGGER trg_acct_restriction_bi
BEFORE INSERT ON acct_restriction
FOR EACH ROW
DECLARE
  v_scope   restriction_type.scope%TYPE;
  v_product dep_account.product%TYPE;
  v_fraud   NUMBER;
BEGIN
  SELECT scope INTO v_scope FROM restriction_type WHERE type_code = :NEW.type_code;
  SELECT product INTO v_product FROM dep_account WHERE acct_no = :NEW.acct_no;

  IF v_scope = '금액' AND :NEW.amount IS NULL THEN
    RAISE_APPLICATION_ERROR(-20601, '금액 제한에는 제한 금액이 있어야 합니다');
  ELSIF v_scope = '전부' AND :NEW.amount IS NOT NULL THEN
    RAISE_APPLICATION_ERROR(-20602, '계좌 전부 제한에는 금액을 적지 않습니다');
  END IF;

  -- 예금거래기본약관 제12조제2항
  IF :NEW.type_code = 'PLEDGE' AND v_product = '입출금' THEN
    RAISE_APPLICATION_ERROR(-20603, '입출금이 자유로운 예금은 질권설정할 수 없습니다(예금거래기본약관 제12조제2항)');
  END IF;

  -- 통신사기피해환급법 제4조의2제1항
  IF :NEW.type_code IN ('COURT_SEIZE', 'TAX_SEIZE', 'PLEDGE') THEN
    SELECT COUNT(*) INTO v_fraud FROM acct_restriction
     WHERE acct_no = :NEW.acct_no AND type_code = 'FRAUD_STOP' AND status = '유효';
    IF v_fraud > 0 THEN
      RAISE_APPLICATION_ERROR(-20604, '전기통신금융사기 지급정지 중인 계좌입니다. 담당자 확인이 필요합니다(통신사기피해환급법 제4조의2)');
    END IF;
  END IF;
END;
/

-- 계좌별 지급 가능 금액. 계좌 전부 제한이 하나라도 있으면 0, 아니면 잔액에서 금액 제한의 합계를 뺀다
-- 해제한 제한은 계산에 넣지 않는다(status가 유효인 행만 조인한다).
-- 금액 제한의 합계가 잔액보다 크면 지급 가능 금액은 음수가 아니라 0이다(GREATEST)
CREATE OR REPLACE VIEW v_payable AS
SELECT a.acct_no, a.product, a.balance,
       NVL(SUM(CASE WHEN t.scope = '금액' THEN r.amount END), 0) AS restricted_amt,
       NVL(MAX(CASE WHEN t.scope = '전부' THEN 'Y' END), 'N') AS whole_stop,
       CASE WHEN MAX(CASE WHEN t.scope = '전부' THEN 1 ELSE 0 END) = 1 THEN 0
            ELSE GREATEST(a.balance - NVL(SUM(CASE WHEN t.scope = '금액' THEN r.amount END), 0), 0)
       END AS payable
  FROM dep_account a
  LEFT JOIN acct_restriction r ON r.acct_no = a.acct_no AND r.status = '유효'
  LEFT JOIN restriction_type t ON t.type_code = r.type_code
 GROUP BY a.acct_no, a.product, a.balance;
