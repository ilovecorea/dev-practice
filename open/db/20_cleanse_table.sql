-- 정제 대상과 정제 값을 기록하는 테이블을 만든다. TOBE로 접속해 실행한다.
CREATE TABLE cleanse_list (
  run_tag       VARCHAR2(10)  NOT NULL,
  rule_id       VARCHAR2(5)   NOT NULL,
  action        VARCHAR2(5)   NOT NULL,
  table_name    VARCHAR2(30)  NOT NULL,
  key_value     VARCHAR2(20)  NOT NULL,
  column_name   VARCHAR2(30),
  before_value  VARCHAR2(100),
  after_value   VARCHAR2(100),
  logged_at     DATE          DEFAULT SYSDATE NOT NULL,
  CONSTRAINT pk_cleanse_list PRIMARY KEY (run_tag, rule_id, key_value),
  CONSTRAINT ck_cleanse_action CHECK (action IN ('FIX', 'EXCL', 'CHECK'))
);
