DELETE FROM txn_history WHERE txn_type IN ('11', '21');
ALTER TABLE txn_history DROP CONSTRAINT ck_txn_org;
ALTER TABLE txn_history DROP CONSTRAINT ck_txn_type;
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_type CHECK (txn_type IN ('10', '20'));
ALTER TABLE txn_history DROP CONSTRAINT uk_txn_org;
ALTER TABLE txn_history DROP CONSTRAINT fk_txn_org;
ALTER TABLE txn_history DROP COLUMN org_txn_no;
