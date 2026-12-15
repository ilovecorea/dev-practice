-- 11편: 영업일 달력과 일마감 테이블을 만든다. DEPOSIT 사용자로 접속해 실행한다.

CREATE TABLE holiday (
  holiday_date  DATE           NOT NULL,
  holiday_name  VARCHAR2(60)   NOT NULL,
  CONSTRAINT pk_holiday PRIMARY KEY (holiday_date)
);
COMMENT ON TABLE holiday IS '휴일. 관공서의 공휴일에 관한 규정의 공휴일 가운데 일요일이 아닌 날';

-- 실습 달력 범위(2026-12-01 ~ 2027-01-31)의 공휴일. 날짜가 고정된 두 날만 넣는다.
INSERT INTO holiday VALUES (DATE '2026-12-25', '기독탄신일');
INSERT INTO holiday VALUES (DATE '2027-01-01', '1월 1일');

CREATE TABLE business_calendar (
  cal_date      DATE      NOT NULL,
  business_yn   CHAR(1)   NOT NULL,
  CONSTRAINT pk_business_calendar PRIMARY KEY (cal_date),
  CONSTRAINT ck_business_calendar_yn CHECK (business_yn IN ('Y', 'N'))
);
COMMENT ON TABLE business_calendar IS '영업일 달력. 토요일, 일요일, 휴일은 영업일이 아니다';

INSERT INTO business_calendar (cal_date, business_yn)
SELECT d.cal_date,
       CASE WHEN d.cal_date - TRUNC(d.cal_date, 'IW') >= 5 OR h.holiday_date IS NOT NULL THEN 'N' ELSE 'Y' END
  FROM (SELECT DATE '2026-12-01' + LEVEL - 1 AS cal_date
          FROM dual
        CONNECT BY LEVEL <= DATE '2027-02-01' - DATE '2026-12-01') d
  LEFT JOIN holiday h ON h.holiday_date = d.cal_date;

CREATE TABLE daily_close (
  biz_date       DATE         NOT NULL,
  txn_count      NUMBER(10)   NOT NULL,
  credit_amt     NUMBER(17)   NOT NULL,
  debit_amt      NUMBER(17)   NOT NULL,
  exception_cnt  NUMBER(10)   NOT NULL,
  closed_at      TIMESTAMP    DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_daily_close PRIMARY KEY (biz_date),
  CONSTRAINT fk_daily_close_calendar FOREIGN KEY (biz_date) REFERENCES business_calendar (cal_date)
);
COMMENT ON TABLE daily_close IS '일마감 결과. 이 행이 있는 영업일에는 거래를 받지 않는다';
COMMENT ON COLUMN daily_close.credit_amt IS '잔액을 늘린 거래 금액 합계(입금, 출금취소, 결산이자, 해지이자)';
COMMENT ON COLUMN daily_close.debit_amt IS '잔액을 줄인 거래 금액 합계(입금취소, 출금, 원천징수)';
COMMENT ON COLUMN daily_close.exception_cnt IS '잔액이 이어지지 않지만 담당자가 원인을 확인해 예외로 등록한 계좌 수';

CREATE TABLE close_exception (
  biz_date     DATE            NOT NULL,
  account_no   CHAR(11)        NOT NULL,
  reason       VARCHAR2(200)   NOT NULL,
  CONSTRAINT pk_close_exception PRIMARY KEY (biz_date, account_no),
  CONSTRAINT fk_close_exception_account FOREIGN KEY (account_no) REFERENCES account (account_no)
);
COMMENT ON TABLE close_exception IS '일마감 대사에서 잔액이 이어지지 않는 계좌 가운데 담당자가 원인을 확인한 계좌';
COMMIT;

SET LINESIZE 100
SET PAGESIZE 50
COLUMN cal_date FORMAT A16
COLUMN business_yn FORMAT A11
COLUMN holiday_name FORMAT A20
SELECT TO_CHAR(c.cal_date, 'YYYY-MM-DD DY', 'NLS_DATE_LANGUAGE=AMERICAN') AS cal_date, c.business_yn, h.holiday_name
  FROM business_calendar c
  LEFT JOIN holiday h ON h.holiday_date = c.cal_date
 WHERE c.cal_date BETWEEN DATE '2026-12-24' AND DATE '2027-01-04'
 ORDER BY c.cal_date;
