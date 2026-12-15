-- 거래 비율을 구하는 실습용 거래 로그 테이블. 하루 동안 거래 세 종류가 시간대별로 들어온 것처럼 만든다.
-- 실제 업무의 거래 로그가 아니라 실습용으로 만든 값이다. PERF로 접속해 실행한다.
CREATE TABLE tx_log (
  tx_time  TIMESTAMP     NOT NULL,
  tx_code  VARCHAR2(10)  NOT NULL   -- BAL 잔액 조회, HIST 거래 내역 조회, XFER 계좌 이체
);

INSERT /*+ APPEND */ INTO tx_log (tx_time, tx_code)
WITH minutes AS (
  SELECT TIMESTAMP '2026-12-01 00:00:00' + NUMTODSINTERVAL(LEVEL - 1, 'MINUTE') AS m
  FROM dual CONNECT BY LEVEL <= 1440
), load AS (
  -- 1분당 거래 건수. 급여일이라 10시부터 10분 동안 거래가 몰린다
  SELECT m,
         CASE
           WHEN m >= TIMESTAMP '2026-12-01 10:00:00'
            AND m <  TIMESTAMP '2026-12-01 10:10:00' THEN 12000
           WHEN TO_CHAR(m, 'HH24') BETWEEN '09' AND '11' THEN 3000
           WHEN TO_CHAR(m, 'HH24') BETWEEN '12' AND '17' THEN 2000
           WHEN TO_CHAR(m, 'HH24') BETWEEN '07' AND '21' THEN 400
           ELSE 30
         END AS per_min,
         CASE WHEN m >= TIMESTAMP '2026-12-01 10:00:00'
               AND m <  TIMESTAMP '2026-12-01 10:10:00' THEN 1 ELSE 0 END AS payday
  FROM minutes
), mix AS (
  -- 거래별 비중(%). 평소와 급여 이체가 몰리는 10분이 다르다
  SELECT 'BAL' AS tx_code, 55 AS normal, 45 AS payday FROM dual UNION ALL
  SELECT 'HIST', 30, 25 FROM dual UNION ALL
  SELECT 'XFER', 15, 30 FROM dual
)
SELECT l.m + NUMTODSINTERVAL(DBMS_RANDOM.VALUE(0, 60), 'SECOND'), x.tx_code
FROM load l
CROSS JOIN mix x
CROSS JOIN LATERAL (
  SELECT LEVEL AS n FROM dual
  CONNECT BY LEVEL <= ROUND(l.per_min * CASE l.payday WHEN 1 THEN x.payday ELSE x.normal END / 100)
);

COMMIT;
