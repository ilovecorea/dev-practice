-- 검증 항목별 결과를 기록하는 테이블을 만든다. TOBE로 접속해 실행한다.
CREATE TABLE verify_result (
  run_tag     VARCHAR2(10)  NOT NULL,
  check_id    VARCHAR2(20)  NOT NULL,
  check_type  VARCHAR2(20)  NOT NULL,
  item        VARCHAR2(100) NOT NULL,
  asis_val    NUMBER,
  excl_val    NUMBER,
  tobe_val    NUMBER,
  diff        NUMBER,
  result      VARCHAR2(4)   NOT NULL,
  checked_at  DATE          DEFAULT SYSDATE NOT NULL,
  CONSTRAINT pk_verify_result PRIMARY KEY (run_tag, check_id),
  CONSTRAINT ck_verify_result CHECK (result IN ('PASS', 'FAIL'))
);
