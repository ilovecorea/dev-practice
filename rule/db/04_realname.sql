-- 실지명의와 실명확인 증표의 조합(시행령 제3조, 제4조의2), 고객, 실명확인 기록, 계좌
-- 금융 업무 규정 실습 2편 "테이블 만들기" 절에서 쓴다. 1편의 02번, 03번을 실행한 뒤 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 고객 구분별로 쓸 수 있는 실지명의(실명번호)의 종류와 근거 조문
CREATE TABLE rn_name_rule (
  cust_type VARCHAR2(20) NOT NULL,
  rn_type   VARCHAR2(30) NOT NULL,
  article   VARCHAR2(100) NOT NULL,
  CONSTRAINT pk_rn_name_rule PRIMARY KEY (cust_type, rn_type)
);

-- 고객 구분과 실명번호 종류별로 쓸 수 있는 실명확인 증표와 근거 조문
CREATE TABLE rn_doc_rule (
  cust_type VARCHAR2(20) NOT NULL,
  rn_type   VARCHAR2(30) NOT NULL,
  id_doc    VARCHAR2(60) NOT NULL,
  article   VARCHAR2(100) NOT NULL,
  CONSTRAINT pk_rn_doc_rule PRIMARY KEY (cust_type, rn_type, id_doc),
  CONSTRAINT fk_rn_doc_rule_name FOREIGN KEY (cust_type, rn_type) REFERENCES rn_name_rule (cust_type, rn_type)
);

-- 고객. 실명번호는 암호문(rn_enc), 중복 확인용 해시(rn_hash), 화면 표시용 마스킹 값(rn_masked)으로 저장한다.
-- rn_hash의 UNIQUE 제약 조건으로 같은 실명번호의 고객을 두 번 등록할 수 없게 한다.
-- 고객 구분과 실명번호 종류는 rn_name_rule에 있는 조합만 넣을 수 있다
CREATE TABLE customer (
  cust_no   VARCHAR2(10)  PRIMARY KEY,
  cust_type VARCHAR2(20)  NOT NULL,
  cust_name VARCHAR2(100) NOT NULL,
  rn_type   VARCHAR2(30)  NOT NULL,
  rn_enc    RAW(100)      NOT NULL,
  rn_hash   RAW(32)       NOT NULL CONSTRAINT uq_customer_rn_hash UNIQUE,
  rn_masked VARCHAR2(30)  NOT NULL,
  CONSTRAINT fk_customer_name_rule FOREIGN KEY (cust_type, rn_type) REFERENCES rn_name_rule (cust_type, rn_type)
);

-- 실명확인 기록. 누가(checker_id) 언제(checked_at) 어떤 증표(id_doc)로 확인했는지 남긴다.
-- explained는 차명거래 금지를 거래자에게 설명했는지다.
-- 증표는 rn_doc_rule에 있는 조합만 넣을 수 있다.
-- UNIQUE (check_id, cust_no)는 account에서 복합 외래 키로 참조할 수 있게 둔다
CREATE TABLE rn_check (
  check_id   NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  cust_no    VARCHAR2(10) NOT NULL REFERENCES customer (cust_no),
  cust_type  VARCHAR2(20) NOT NULL,
  rn_type    VARCHAR2(30) NOT NULL,
  id_doc     VARCHAR2(60) NOT NULL,
  checked_at TIMESTAMP    NOT NULL,
  checker_id VARCHAR2(20) NOT NULL,
  explained  CHAR(1)      NOT NULL CONSTRAINT ck_rn_check_explained CHECK (explained IN ('Y', 'N')),
  CONSTRAINT fk_rn_check_doc_rule FOREIGN KEY (cust_type, rn_type, id_doc) REFERENCES rn_doc_rule (cust_type, rn_type, id_doc),
  CONSTRAINT uq_rn_check_cust UNIQUE (check_id, cust_no)
);

-- 계좌. 외래 키를 (rn_check_id, cust_no)로 걸어, 같은 고객의 실명확인 기록이 있어야 개설할 수 있게 한다
CREATE TABLE account (
  acct_no     VARCHAR2(20) PRIMARY KEY,
  cust_no     VARCHAR2(10) NOT NULL REFERENCES customer (cust_no),
  opened_at   TIMESTAMP    NOT NULL,
  rn_check_id NUMBER       NOT NULL,
  CONSTRAINT fk_account_rn_check FOREIGN KEY (rn_check_id, cust_no) REFERENCES rn_check (check_id, cust_no)
);
