-- 리허설 단계별 소요 시간을 기록할 테이블을 만든다. TOBE로 접속해 실행한다.
CREATE TABLE rehearsal_log (
  run_tag     VARCHAR2(10)  NOT NULL,
  step_no     NUMBER(3)     NOT NULL,
  step_name   VARCHAR2(60)  NOT NULL,
  started_at  TIMESTAMP     NOT NULL,
  ended_at    TIMESTAMP,
  CONSTRAINT pk_rehearsal_log PRIMARY KEY (run_tag, step_no)
);
