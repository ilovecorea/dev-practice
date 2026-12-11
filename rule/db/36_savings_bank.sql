-- 지급준비자산과 감독 보고 기한을 계산하는 테이블. 6~8편의 테이블과 관계없이 따로 만든다
-- 금융 업무 규정 실습 9편 "테이블과 뷰 만들기" 절에서 쓴다. 1편의 01번으로 만든 계정만 있으면 된다.
-- RULEBOOK 계정으로 실행한다.
SET ECHO OFF FEEDBACK ON

-- 본점과 지점을 합친 날짜별 수신 잔액(감독규정 제24조제3항)
CREATE TABLE sb_daily_balance (
  base_date DATE        NOT NULL,
  kind      VARCHAR2(10) NOT NULL CONSTRAINT ck_sb_daily_kind CHECK (kind IN ('부금', '적금', '예금')),
  balance   NUMBER(18)  NOT NULL CONSTRAINT ck_sb_daily_balance CHECK (balance >= 0),
  CONSTRAINT pk_sb_daily_balance PRIMARY KEY (base_date, kind)
);

-- 분기말 대차대조표. 감독규정 제24조의 자기자본은 자산총액에서 부채총액을 뺀 금액이다(감독규정 제4조제5항)
CREATE TABLE sb_quarter_bs (
  quarter_end  DATE       PRIMARY KEY,
  total_assets NUMBER(18) NOT NULL,
  total_liab   NUMBER(18) NOT NULL
);

-- 감독규정 제24조의 비율. 규정이 바뀌면 코드가 아니라 이 행을 고친다
CREATE TABLE sb_reserve_rate (
  rate_code VARCHAR2(20) PRIMARY KEY,
  rate      NUMBER(5, 4)  NOT NULL,
  basis     VARCHAR2(200) NOT NULL
);

-- 지급준비자산 예치 실적
-- 기준월과 자산 종류마다 한 행이다. base_month에는 그달 1일을 넣는다
CREATE TABLE sb_reserve_holding (
  base_month   DATE         NOT NULL,
  asset_kind   VARCHAR2(20) NOT NULL
               CONSTRAINT ck_sb_holding_kind CHECK (asset_kind IN ('중앙회예탁금', '유가증권')),
  amount       NUMBER(18)   NOT NULL CONSTRAINT ck_sb_holding_amount CHECK (amount >= 0),
  deposited_on DATE         NOT NULL,
  CONSTRAINT pk_sb_reserve_holding PRIMARY KEY (base_month, asset_kind)
);

-- 월별 필요 지급준비자산. 월평균은 그달의 매일 잔액 합계를 그달의 날수로 나눈다
-- 월평균의 원 미만은 버리고(FLOOR) 필요 금액의 원 미만은 올린다(CEIL). 실습에서 정한 가정이다.
-- days_loaded는 그달에 잔액이 들어 있는 날수다. 그달의 날수와 다르면 월평균이 작게 계산된다.
-- 예금은 월평균에서 자기자본을 뺀 금액에 비율을 곱하고, 자기자본이 더 크면 0으로 둔다.
-- deposit_due는 예치 기한인 다음 달 10일이다
CREATE OR REPLACE VIEW v_reserve_required AS
WITH avg_bal AS (
  SELECT TRUNC(base_date, 'MM') AS base_month,
         FLOOR(SUM(CASE WHEN kind IN ('부금', '적금') THEN balance END)
               / EXTRACT(DAY FROM LAST_DAY(TRUNC(base_date, 'MM')))) AS avg_installment,
         FLOOR(SUM(CASE WHEN kind = '예금' THEN balance END)
               / EXTRACT(DAY FROM LAST_DAY(TRUNC(base_date, 'MM')))) AS avg_deposit,
         COUNT(DISTINCT base_date) AS days_loaded
    FROM sb_daily_balance
   GROUP BY TRUNC(base_date, 'MM')
), req AS (
  SELECT a.base_month, a.days_loaded, a.avg_installment, a.avg_deposit,
         -- 기준월 전에 끝난 가장 최근 분기말의 자기자본을 쓴다(실습 가정)
         (SELECT b.total_assets - b.total_liab FROM sb_quarter_bs b
           WHERE b.quarter_end = (SELECT MAX(q.quarter_end) FROM sb_quarter_bs q
                                   WHERE q.quarter_end < a.base_month)) AS equity
    FROM avg_bal a
)
SELECT r.base_month, r.days_loaded, r.avg_installment, r.avg_deposit, r.equity,
       CEIL(r.avg_installment * (SELECT rate FROM sb_reserve_rate WHERE rate_code = 'INSTALLMENT')) AS req_installment,
       CEIL(GREATEST(r.avg_deposit - r.equity, 0)
            * (SELECT rate FROM sb_reserve_rate WHERE rate_code = 'DEPOSIT')) AS req_deposit,
       ADD_MONTHS(r.base_month, 1) + 9 AS deposit_due
  FROM req r;

-- 예치 실적을 필요 금액과 비교한다
-- 중앙회 예탁금의 필요 금액(req_central)은 필요 합계에 CENTRAL_SHARE 비율을 곱해 올린 값이다
CREATE OR REPLACE VIEW v_reserve_check AS
SELECT q.base_month, q.req_installment + q.req_deposit AS req_total,
       CEIL((q.req_installment + q.req_deposit)
            * (SELECT rate FROM sb_reserve_rate WHERE rate_code = 'CENTRAL_SHARE')) AS req_central,
       NVL(SUM(h.amount), 0) AS held_total,
       NVL(SUM(CASE WHEN h.asset_kind = '중앙회예탁금' THEN h.amount END), 0) AS held_central,
       MAX(h.deposited_on) AS last_deposited, q.deposit_due
  FROM v_reserve_required q
  LEFT JOIN sb_reserve_holding h ON h.base_month = q.base_month
 GROUP BY q.base_month, q.req_installment, q.req_deposit, q.deposit_due;

-- 감독 보고와 공시의 기한 규칙
CREATE TABLE sb_report_rule (
  report_code   VARCHAR2(20)  PRIMARY KEY,
  report_name   VARCHAR2(60)  NOT NULL,
  submitter     VARCHAR2(20)  NOT NULL,
  base_kind     VARCHAR2(10)  NOT NULL CONSTRAINT ck_sb_rule_base CHECK (base_kind IN ('월말', '분기말', '결산일')),
  due_rule      VARCHAR2(20)  NOT NULL
                CONSTRAINT ck_sb_rule_due CHECK (due_rule IN ('다음달말일', '다음달10일', '1개월', '2개월', '3개월')),
  -- Y이면 결산일과 겹치는 기준일에는 만들지 않는다(결산일의 결산 결과는 결산 경영공시에 들어간다고 해석)
  skip_on_closing CHAR(1) DEFAULT 'N' NOT NULL CONSTRAINT ck_sb_rule_skip CHECK (skip_on_closing IN ('Y', 'N')),
  basis         VARCHAR2(200) NOT NULL
);

-- 기준일. 한 날짜가 월말, 분기말, 결산일을 겸할 수 있다
CREATE TABLE sb_base_date (
  base_date DATE        NOT NULL,
  base_kind VARCHAR2(10) NOT NULL CONSTRAINT ck_sb_base_kind CHECK (base_kind IN ('월말', '분기말', '결산일')),
  CONSTRAINT pk_sb_base_date PRIMARY KEY (base_date, base_kind)
);

-- 토요일과 일요일이 아닌 공휴일
CREATE TABLE sb_holiday (
  holiday DATE PRIMARY KEY,
  name    VARCHAR2(40) NOT NULL
);

-- 기한과 제출 목표일. 기한이 토요일, 일요일, 공휴일이면 앞의 영업일을 제출 목표일로 잡는다
-- 기한 규칙(due_rule)에 따라 기준일에서 기한을 계산한다.
-- 제출 목표일은 기한부터 하루씩 거슬러 7일을 만들고, 그 가운데 영업일인 가장 늦은 날로 잡는다
CREATE OR REPLACE VIEW v_report_due AS
WITH due AS (
  SELECT r.report_code, r.report_name, r.submitter, b.base_date,
         CASE r.due_rule
           WHEN '다음달말일' THEN LAST_DAY(ADD_MONTHS(b.base_date, 1))
           WHEN '다음달10일' THEN TRUNC(ADD_MONTHS(b.base_date, 1), 'MM') + 9
           WHEN '1개월'      THEN ADD_MONTHS(b.base_date, 1)
           WHEN '2개월'      THEN ADD_MONTHS(b.base_date, 2)
           WHEN '3개월'      THEN ADD_MONTHS(b.base_date, 3)
         END AS due_date
    FROM sb_report_rule r
    JOIN sb_base_date b ON b.base_kind = r.base_kind
   WHERE NOT (r.skip_on_closing = 'Y'
              AND EXISTS (SELECT 1 FROM sb_base_date c
                           WHERE c.base_date = b.base_date AND c.base_kind = '결산일'))
)
SELECT d.*,
       (SELECT MAX(c.dt) FROM (SELECT d.due_date - LEVEL + 1 AS dt FROM dual CONNECT BY LEVEL <= 7) c
         WHERE TO_CHAR(c.dt, 'DY', 'NLS_DATE_LANGUAGE=ENGLISH') NOT IN ('SAT', 'SUN')
           AND c.dt NOT IN (SELECT h.holiday FROM sb_holiday h)) AS target_date
  FROM due d;
