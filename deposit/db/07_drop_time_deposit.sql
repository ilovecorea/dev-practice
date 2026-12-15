-- 7편: 정기예금 실습을 되돌린다. 실습을 처음부터 다시 할 때만 실행한다.

DELETE FROM txn_history WHERE txn_type = '31';
DELETE FROM product_rate WHERE product_code = '201' AND rate_kind IN ('A', 'E');

ALTER TABLE txn_history DROP CONSTRAINT ck_txn_org;
ALTER TABLE txn_history DROP CONSTRAINT ck_txn_type;
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_type
    CHECK (txn_type IN ('10', '11', '20', '21', '30'));
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_org CHECK (
       (txn_type IN ('10', '20', '30') AND org_txn_no IS NULL)
    OR (txn_type IN ('11', '21') AND org_txn_no IS NOT NULL));
ALTER TABLE account DROP (term_month, contract_rate);
COMMIT;
