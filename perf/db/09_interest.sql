-- 8편: 이자 결산 배치 실습용 예금 계좌 100만 개와 이자 내역 테이블을 만든다. PERF로 접속해 실행한다.
CREATE TABLE deposit (
  account_no          VARCHAR2(20)  PRIMARY KEY,
  balance             NUMBER(15)    NOT NULL,
  rate                NUMBER(6,4)   NOT NULL,     -- 연이율(0.0250 = 2.5%)
  last_interest_date  DATE          NOT NULL      -- 마지막으로 이자를 결산한 기준일
);

-- 같은 계좌, 같은 기준일의 이자를 두 번 넣지 못하게 기본 키로 막는다
CREATE TABLE interest_log (
  account_no  VARCHAR2(20)  NOT NULL,
  base_date   DATE          NOT NULL,
  interest    NUMBER(15)    NOT NULL,
  CONSTRAINT interest_log_pk PRIMARY KEY (account_no, base_date)
);

INSERT /*+ APPEND */ INTO deposit (account_no, balance, rate, last_interest_date)
SELECT 'D' || LPAD(LEVEL, 9, '0'),
       MOD(LEVEL * 7919, 10000000) + 10000,
       CASE MOD(LEVEL, 3) WHEN 0 THEN 0.0200 WHEN 1 THEN 0.0250 ELSE 0.0300 END,
       DATE '2026-09-30'
FROM dual CONNECT BY LEVEL <= 1000000;
COMMIT;
EXEC DBMS_STATS.GATHER_TABLE_STATS(USER, 'DEPOSIT');
SELECT COUNT(*) AS accounts, SUM(balance) AS total FROM deposit;
