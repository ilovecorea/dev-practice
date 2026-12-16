-- 새 시스템의 보통예금 결산이자 처리. 집합 SQL 한 문장으로 계산한다. TOBE로 접속해 실행한다.
-- 이율이 바뀐 날로 기간을 나눠 계산하고, 원 미만은 버린다.
-- 다시 실행할 때는 interest_settlement 와 interest_rate 를 DROP TABLE … PURGE 로 지운 뒤 실행한다.
CREATE TABLE interest_rate (
  product_code    VARCHAR2(10) NOT NULL,
  effective_from  DATE         NOT NULL,
  annual_rate     NUMBER(6,3)  NOT NULL,
  CONSTRAINT pk_interest_rate PRIMARY KEY (product_code, effective_from)
);
INSERT INTO interest_rate VALUES ('DEMAND01', DATE '2015-01-01', 0.1);
INSERT INTO interest_rate VALUES ('DEMAND01', DATE '2026-04-01', 0.2);
COMMIT;

CREATE TABLE interest_settlement (
  account_no   VARCHAR2(14) NOT NULL,
  base_date    DATE         NOT NULL,
  start_date   DATE         NOT NULL,
  end_date     DATE         NOT NULL,
  jeoksu       NUMBER(20)   NOT NULL,
  interest_exact NUMBER     NOT NULL,
  interest     NUMBER(15)   NOT NULL,
  income_tax   NUMBER(15)   NOT NULL,
  local_tax    NUMBER(15)   NOT NULL,
  CONSTRAINT pk_interest_settlement PRIMARY KEY (account_no, base_date)
);

CREATE OR REPLACE PROCEDURE p_settle_interest (p_base DATE, p_from DATE, p_to DATE) AS
BEGIN
  DELETE FROM interest_settlement WHERE base_date = p_base;
  INSERT INTO interest_settlement
  WITH acc AS (   -- 결산 대상 계좌와 계산 시작일
    SELECT account_no, GREATEST(p_from, opened_on + 1) strt
      FROM account
     WHERE product_code = 'DEMAND01' AND opened_on <= p_to
       AND (closed_on IS NULL OR closed_on > p_to)
  ),
  ev AS (         -- 시작일의 잔액과, 기간 안의 거래 후 잔액
    SELECT a.account_no, a.strt d, 0 ord,
           NVL((SELECT MAX(t.balance_after) KEEP (DENSE_RANK LAST ORDER BY t.seq)
                  FROM account_transaction t
                 WHERE t.account_no = a.account_no AND t.transacted_at < a.strt), 0) bal
      FROM acc a
    UNION ALL
    SELECT t.account_no, TRUNC(t.transacted_at), t.seq, t.balance_after
      FROM account_transaction t JOIN acc a ON a.account_no = t.account_no
     WHERE t.transacted_at >= a.strt AND t.transacted_at < p_to + 1
  ),
  dayb AS (       -- 날짜별 최종 잔액
    SELECT account_no, d, MAX(bal) KEEP (DENSE_RANK LAST ORDER BY ord) bal FROM ev GROUP BY account_no, d
  ),
  seg AS (        -- 같은 잔액이 유지된 구간
    SELECT account_no, bal, d seg_from,
           NVL(LEAD(d) OVER (PARTITION BY account_no ORDER BY d), p_to + 1) seg_to
      FROM dayb
  ),
  rt AS (         -- 같은 이율이 적용되는 구간
    SELECT annual_rate, effective_from r_from,
           NVL(LEAD(effective_from) OVER (ORDER BY effective_from), DATE '9999-12-31') r_to
      FROM interest_rate WHERE product_code = 'DEMAND01'
  ),
  x AS (          -- 잔액 구간과 이율 구간이 겹치는 기간
    SELECT s.account_no, s.bal, r.annual_rate,
           LEAST(s.seg_to, r.r_to) - GREATEST(s.seg_from, r.r_from) days
      FROM seg s JOIN rt r ON r.r_from < s.seg_to AND r.r_to > s.seg_from
  ),
  i AS (
    SELECT account_no, SUM(bal * days) jeoksu, SUM(bal * days * annual_rate) / 36500 interest_exact
      FROM x GROUP BY account_no
  )
  SELECT i.account_no, p_base, a.strt, p_to, i.jeoksu, i.interest_exact, TRUNC(i.interest_exact),
         TRUNC(TRUNC(i.interest_exact) * 0.14, -1), TRUNC(TRUNC(TRUNC(i.interest_exact) * 0.14, -1) * 0.1, -1)
    FROM i JOIN acc a ON a.account_no = i.account_no;
  COMMIT;
END;
/
SHOW ERRORS
