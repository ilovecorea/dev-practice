-- 9편: 이자에서 원천징수한 세금을 거래와 세금 내역으로 남긴다. DEPOSIT 사용자로 접속해 실행한다.

ALTER TABLE txn_history DROP CONSTRAINT ck_txn_org;
ALTER TABLE txn_history DROP CONSTRAINT ck_txn_type;
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_type
    CHECK (txn_type IN ('10', '11', '20', '21', '30', '31', '40'));
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_org CHECK (
       (txn_type IN ('10', '20', '30', '31', '40') AND org_txn_no IS NULL)
    OR (txn_type IN ('11', '21') AND org_txn_no IS NOT NULL));
COMMENT ON COLUMN txn_history.txn_type IS '10 입금, 11 입금취소, 20 출금, 21 출금취소, 30 결산이자, 31 해지이자, 40 원천징수';

CREATE TABLE interest_tax (
  tax_txn_no       NUMBER(12)   NOT NULL,
  interest_txn_no  NUMBER(12)   NOT NULL,
  account_no       CHAR(11)     NOT NULL,
  biz_date         DATE         NOT NULL,
  interest         NUMBER(15)   NOT NULL,
  income_tax_rate  NUMBER(5,2)  NOT NULL,
  income_tax       NUMBER(15)   NOT NULL,
  local_tax        NUMBER(15)   NOT NULL,
  CONSTRAINT pk_interest_tax PRIMARY KEY (tax_txn_no),
  CONSTRAINT uk_interest_tax_interest UNIQUE (interest_txn_no),
  CONSTRAINT fk_interest_tax_txn FOREIGN KEY (tax_txn_no) REFERENCES txn_history (txn_no),
  CONSTRAINT fk_interest_tax_interest FOREIGN KEY (interest_txn_no) REFERENCES txn_history (txn_no),
  CONSTRAINT ck_interest_tax_amount CHECK (interest > 0 AND income_tax >= 0 AND local_tax >= 0)
);
COMMENT ON TABLE interest_tax IS '이자 거래별 원천징수 내역';
COMMENT ON COLUMN interest_tax.biz_date IS '원천징수한 날. 이자를 지급한 날과 같다';
COMMENT ON COLUMN interest_tax.income_tax IS '이자소득세. 이자 x 원천징수세율에서 10원 미만을 버린다';
COMMENT ON COLUMN interest_tax.local_tax IS '개인지방소득세. 이자소득세 x 10%에서 10원 미만을 버린다';
