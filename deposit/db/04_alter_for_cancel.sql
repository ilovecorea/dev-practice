-- 4편: 취소 거래 구분과 원거래번호
ALTER TABLE txn_history ADD (org_txn_no NUMBER(12));

ALTER TABLE txn_history ADD CONSTRAINT fk_txn_org
    FOREIGN KEY (org_txn_no) REFERENCES txn_history (txn_no);
ALTER TABLE txn_history ADD CONSTRAINT uk_txn_org UNIQUE (org_txn_no);

ALTER TABLE txn_history DROP CONSTRAINT ck_txn_type;
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_type
    CHECK (txn_type IN ('10', '11', '20', '21'));
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_org CHECK (
       (txn_type IN ('10', '20') AND org_txn_no IS NULL)
    OR (txn_type IN ('11', '21') AND org_txn_no IS NOT NULL));

COMMENT ON COLUMN txn_history.txn_type IS '10 입금, 11 입금취소, 20 출금, 21 출금취소';
COMMENT ON COLUMN txn_history.org_txn_no IS '취소 거래가 되돌린 원거래의 거래번호';
