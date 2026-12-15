-- 6편: 결산이자 거래와 이자 결산 내역 테이블을 추가한다. DEPOSIT 사용자로 접속해 실행한다.

ALTER TABLE txn_history DROP CONSTRAINT ck_txn_org;
ALTER TABLE txn_history DROP CONSTRAINT ck_txn_type;
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_type
    CHECK (txn_type IN ('10', '11', '20', '21', '30'));
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_org CHECK (
       (txn_type IN ('10', '20', '30') AND org_txn_no IS NULL)
    OR (txn_type IN ('11', '21') AND org_txn_no IS NOT NULL));

ALTER TABLE txn_history DROP CONSTRAINT ck_txn_channel;
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_channel
    CHECK (channel IN ('01', '02', '03', '09'));

COMMENT ON COLUMN txn_history.txn_type IS '10 입금, 11 입금취소, 20 출금, 21 출금취소, 30 결산이자';
COMMENT ON COLUMN txn_history.channel IS '01 창구, 02 자동화기기, 03 인터넷뱅킹, 09 일괄처리';

CREATE TABLE interest_settle (
  account_no  CHAR(11)    NOT NULL,
  base_date   DATE        NOT NULL,
  from_date   DATE        NOT NULL,
  to_date     DATE        NOT NULL,
  days        NUMBER(5)   NOT NULL,
  jeoksu      NUMBER(20)  NOT NULL,
  interest    NUMBER(15)  NOT NULL,
  txn_no      NUMBER(12),
  created_at  DATE        DEFAULT SYSDATE NOT NULL,
  CONSTRAINT pk_interest_settle PRIMARY KEY (account_no, base_date),
  CONSTRAINT fk_settle_account FOREIGN KEY (account_no) REFERENCES account (account_no),
  CONSTRAINT fk_settle_txn FOREIGN KEY (txn_no) REFERENCES txn_history (txn_no),
  CONSTRAINT ck_settle_period CHECK (from_date < to_date),
  CONSTRAINT ck_settle_interest CHECK (interest >= 0)
);

COMMENT ON TABLE interest_settle IS '입출금이 자유로운 예금의 이자 결산 내역';
COMMENT ON COLUMN interest_settle.base_date IS '결산 기준일';
COMMENT ON COLUMN interest_settle.from_date IS '이자 계산 시작일(최초 예금일 또는 직전 원가일)';
COMMENT ON COLUMN interest_settle.to_date IS '원가일. 이자 계산 기간은 이날 전날까지';
COMMENT ON COLUMN interest_settle.jeoksu IS '이자 계산 기간의 매일 최종 잔액 합계';
COMMENT ON COLUMN interest_settle.txn_no IS '결산이자 거래번호. 이자가 0원이면 비어 있다';
