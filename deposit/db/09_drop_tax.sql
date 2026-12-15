-- 9편: 원천징수 실습을 되돌린다. 실습을 처음부터 다시 할 때만 실행한다.
-- 원천징수 거래를 지우면 계좌 잔액과 거래 내역이 맞지 않으므로, 9편에서 개설한 계좌는 다시 쓰지 않는다.

DROP TABLE interest_tax PURGE;
DELETE FROM txn_history WHERE txn_type = '40';
ALTER TABLE txn_history DROP CONSTRAINT ck_txn_org;
ALTER TABLE txn_history DROP CONSTRAINT ck_txn_type;
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_type
    CHECK (txn_type IN ('10', '11', '20', '21', '30', '31'));
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_org CHECK (
       (txn_type IN ('10', '20', '30', '31') AND org_txn_no IS NULL)
    OR (txn_type IN ('11', '21') AND org_txn_no IS NOT NULL));
COMMIT;
