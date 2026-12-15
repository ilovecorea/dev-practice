-- 7편: JDBC 측정 프로그램이 쓰는 테이블을 만든다. PERF로 접속해 실행한다.
CREATE TABLE bench_log (
  log_id      NUMBER        PRIMARY KEY,
  account_no  VARCHAR2(20)  NOT NULL,
  amount      NUMBER(15)    NOT NULL,
  created_at  TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL
);
