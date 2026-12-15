-- 공통 고객 원장. CUST 사용자로 접속해 실행한다.
-- 실명번호는 암호문(rn_enc), 중복 확인용 해시(rn_hash), 화면용 마스킹 값(rn_masked)으로만 저장한다.
CREATE TABLE customer (
  customer_no    VARCHAR2(10)   NOT NULL,
  customer_name  VARCHAR2(100)  NOT NULL,
  birth_date     DATE           NOT NULL,
  rn_enc         RAW(64)        NOT NULL,
  rn_hash        VARCHAR2(64)   NOT NULL,
  rn_masked      VARCHAR2(14)   NOT NULL,
  phone          VARCHAR2(20),
  address        VARCHAR2(200),
  status         VARCHAR2(10)   DEFAULT 'ACTIVE' NOT NULL,
  merged_into    VARCHAR2(10),
  registered_at  DATE           NOT NULL,
  updated_at     TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_customer PRIMARY KEY (customer_no),
  CONSTRAINT ck_customer_status CHECK (status IN ('ACTIVE', 'MERGED')),
  CONSTRAINT fk_customer_merged FOREIGN KEY (merged_into) REFERENCES customer (customer_no)
);

-- 해시가 같은 고객이 이미 여럿일 수 있으므로(통합 전 데이터) 유니크 인덱스가 아니라 일반 인덱스를 둔다.
CREATE INDEX ix_customer_rn_hash ON customer (rn_hash);

-- 고객 정보 변경 이력. 병합으로 바뀐 연락처도 여기에 남긴다.
CREATE SEQUENCE customer_change_seq START WITH 1 NOCACHE;

CREATE TABLE customer_change (
  change_id    NUMBER(12)     NOT NULL,
  customer_no  VARCHAR2(10)   NOT NULL,
  field_name   VARCHAR2(30)   NOT NULL,
  old_value    VARCHAR2(200),
  new_value    VARCHAR2(200),
  reason       VARCHAR2(100)  NOT NULL,
  changed_at   TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_customer_change PRIMARY KEY (change_id),
  CONSTRAINT fk_change_customer FOREIGN KEY (customer_no) REFERENCES customer (customer_no)
);

-- 고객 병합. 수신과 여신에 차례로 반영하고, 단계마다 상태를 바꾼다.
CREATE SEQUENCE customer_merge_seq START WITH 1 NOCACHE;

CREATE TABLE customer_merge (
  merge_id       NUMBER(12)     NOT NULL,
  from_no        VARCHAR2(10)   NOT NULL,
  to_no          VARCHAR2(10)   NOT NULL,
  reason         VARCHAR2(100)  NOT NULL,
  status         VARCHAR2(12)   DEFAULT 'REQUESTED' NOT NULL,
  deposit_count  NUMBER(5),
  loan_count     NUMBER(5),
  requested_at   TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
  done_at        TIMESTAMP,
  CONSTRAINT pk_customer_merge PRIMARY KEY (merge_id),
  CONSTRAINT fk_merge_from FOREIGN KEY (from_no) REFERENCES customer (customer_no),
  CONSTRAINT fk_merge_to FOREIGN KEY (to_no) REFERENCES customer (customer_no),
  CONSTRAINT ck_merge_status CHECK (status IN ('REQUESTED', 'DEPOSIT_DONE', 'DONE'))
);

-- 수신과 여신이 넘겨준 통합 전 고객 목록을 잠시 담는 적재 테이블. 적재가 끝나면 비운다.
CREATE TABLE customer_load (
  source_system  VARCHAR2(10)   NOT NULL,
  customer_no    VARCHAR2(10)   NOT NULL,
  customer_name  VARCHAR2(100)  NOT NULL,
  birth_date     DATE           NOT NULL,
  real_name_no   VARCHAR2(14)   NOT NULL,
  phone          VARCHAR2(20),
  address        VARCHAR2(200),
  registered_at  DATE           NOT NULL
);
