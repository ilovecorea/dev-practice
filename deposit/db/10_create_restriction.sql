-- 10편: 계좌 제한(사고신고, 지급정지, 압류, 질권)을 등록하고 해제한다. DEPOSIT 사용자로 접속해 실행한다.

CREATE TABLE restriction_type (
  restrict_type  CHAR(2)        NOT NULL,
  name           VARCHAR2(60)   NOT NULL,
  scope          CHAR(1)        NOT NULL,
  basis          VARCHAR2(200)  NOT NULL,
  CONSTRAINT pk_restriction_type PRIMARY KEY (restrict_type),
  CONSTRAINT ck_restriction_type_scope CHECK (scope IN ('A', 'M'))
);
COMMENT ON TABLE restriction_type IS '계좌 제한 종류';
COMMENT ON COLUMN restriction_type.scope IS 'A 계좌 전부의 지급을 막는다, M 정해진 금액만큼 지급을 막는다';

INSERT INTO restriction_type VALUES ('01', '통장, 도장 사고신고', 'A', '예금거래기본약관 제13조, 제14조');
INSERT INTO restriction_type VALUES ('02', '전기통신금융사기 지급정지', 'A', '통신사기피해환급법 제4조');
INSERT INTO restriction_type VALUES ('03', '법원의 채권 압류', 'M', '민사집행법 제223조, 제227조');
INSERT INTO restriction_type VALUES ('04', '국세 체납에 따른 채권 압류', 'M', '국세징수법 제51조, 제52조, 제53조');
INSERT INTO restriction_type VALUES ('05', '예금 질권설정', 'M', '민법 제345조, 제352조, 예금거래기본약관 제12조');

CREATE SEQUENCE restriction_seq START WITH 1 NOCACHE;

CREATE TABLE account_restriction (
  restriction_no  NUMBER(12)     NOT NULL,
  account_no      CHAR(11)       NOT NULL,
  restrict_type   CHAR(2)        NOT NULL,
  amount          NUMBER(15),
  reg_date        DATE           NOT NULL,
  reg_doc         VARCHAR2(100)  NOT NULL,
  release_date    DATE,
  release_doc     VARCHAR2(100),
  CONSTRAINT pk_account_restriction PRIMARY KEY (restriction_no),
  CONSTRAINT fk_restriction_account FOREIGN KEY (account_no) REFERENCES account (account_no),
  CONSTRAINT fk_restriction_type FOREIGN KEY (restrict_type) REFERENCES restriction_type (restrict_type),
  CONSTRAINT ck_restriction_amount CHECK (amount IS NULL OR amount > 0),
  CONSTRAINT ck_restriction_release CHECK (
       (release_date IS NULL AND release_doc IS NULL)
    OR (release_date IS NOT NULL AND release_doc IS NOT NULL AND release_date >= reg_date))
);
CREATE INDEX ix_restriction_account ON account_restriction (account_no, release_date);
COMMENT ON TABLE account_restriction IS '계좌별 제한 등록과 해제 이력';
COMMENT ON COLUMN account_restriction.amount IS '금액 제한(scope M)의 제한 금액. 계좌 전부 제한이면 비운다';
COMMENT ON COLUMN account_restriction.reg_doc IS '등록 근거 문서(신고서, 압류명령, 통지서 등)의 번호';
COMMENT ON COLUMN account_restriction.release_doc IS '해제 근거 문서의 번호. 해제하지 않았으면 비운다';
COMMIT;

SELECT restrict_type, name, scope FROM restriction_type ORDER BY restrict_type;
