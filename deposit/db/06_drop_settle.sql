-- 6편: 결산 실습을 되돌린다. 실습을 처음부터 다시 할 때만 실행한다.

DROP TABLE interest_settle PURGE;
DELETE FROM txn_history WHERE txn_type = '30';

ALTER TABLE txn_history DROP CONSTRAINT ck_txn_org;
ALTER TABLE txn_history DROP CONSTRAINT ck_txn_type;
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_type
    CHECK (txn_type IN ('10', '11', '20', '21'));
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_org CHECK (
       (txn_type IN ('10', '20') AND org_txn_no IS NULL)
    OR (txn_type IN ('11', '21') AND org_txn_no IS NOT NULL));
ALTER TABLE txn_history DROP CONSTRAINT ck_txn_channel;
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_channel CHECK (channel IN ('01', '02', '03'));
COMMIT;
