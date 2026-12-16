-- 오픈 당일에 쓰는 테이블을 만든다. TOBE로 접속해 실행한다.
-- CUTOVER_SNAPSHOT: 이전 시스템의 건수와 금액 합계를 시점별로 기록한다.
-- GO_NOGO_RESULT: 진행 판단 기준마다 판정 결과를 기록한다.
CREATE TABLE cutover_snapshot (
  snap_tag  VARCHAR2(10)  NOT NULL,
  item      VARCHAR2(40)  NOT NULL,
  val       NUMBER        NOT NULL,
  taken_at  DATE          DEFAULT SYSDATE NOT NULL,
  CONSTRAINT pk_cutover_snapshot PRIMARY KEY (snap_tag, item)
);
CREATE TABLE go_nogo_result (
  run_tag    VARCHAR2(10)  NOT NULL,
  crit_id    VARCHAR2(5)   NOT NULL,
  criterion  VARCHAR2(60)  NOT NULL,
  actual     VARCHAR2(30)  NOT NULL,
  expected   VARCHAR2(30)  NOT NULL,
  result     VARCHAR2(4)   NOT NULL CHECK (result IN ('PASS', 'FAIL')),
  judged_at  DATE          DEFAULT SYSDATE NOT NULL,
  CONSTRAINT pk_go_nogo_result PRIMARY KEY (run_tag, crit_id)
);
