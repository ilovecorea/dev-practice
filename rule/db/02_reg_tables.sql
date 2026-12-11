-- 규정 문서, 규정 수치, 업무 규칙의 근거를 담는 테이블
-- 금융 업무 규정 실습 1편 "규정 근거 테이블" 절에서 쓴다. 뒤 편의 스크립트도 이 세 테이블에 근거를 더한다.
-- RULEBOOK 계정으로 실행한다.
-- 규정 문서. doc_level은 문서의 단계(법률, 대통령령, 총리령, 고시, 세칙, 약관)이고,
-- parent_doc_id는 바로 위 단계의 문서, notice_no는 공포 번호나 고시 번호, eff_date는 시행일이다
CREATE TABLE reg_doc (
  doc_id        VARCHAR2(20)  PRIMARY KEY,
  doc_name      VARCHAR2(200) NOT NULL,
  doc_level     VARCHAR2(20)  NOT NULL
                CONSTRAINT ck_reg_doc_level CHECK (doc_level IN ('법률', '대통령령', '총리령', '고시', '세칙', '약관')),
  authority     VARCHAR2(100) NOT NULL,
  parent_doc_id VARCHAR2(20)  REFERENCES reg_doc (doc_id),
  notice_no     VARCHAR2(100),
  eff_date      DATE          NOT NULL
);

-- 규정 수치. 수치가 바뀌면 행을 고치지 않고 적용 기간(eff_from, eff_to)이 다른 행을 더한다.
-- eff_to가 비어 있으면 종료일이 정해지지 않은 값이다. article에는 근거 조문을 적는다
CREATE TABLE reg_param (
  param_code  VARCHAR2(30)  NOT NULL,
  doc_id      VARCHAR2(20)  NOT NULL REFERENCES reg_doc (doc_id),
  article     VARCHAR2(100) NOT NULL,
  param_value NUMBER(18)    NOT NULL,
  eff_from    DATE          NOT NULL,
  eff_to      DATE,
  CONSTRAINT pk_reg_param PRIMARY KEY (param_code, eff_from),
  CONSTRAINT ck_reg_param_period CHECK (eff_to IS NULL OR eff_to >= eff_from)
);

-- 업무 규칙마다 근거 문서와 조문을 적는다
CREATE TABLE reg_rule (
  rule_id   VARCHAR2(20)  PRIMARY KEY,
  rule_name VARCHAR2(200) NOT NULL,
  doc_id    VARCHAR2(20)  NOT NULL REFERENCES reg_doc (doc_id),
  article   VARCHAR2(100) NOT NULL
);
