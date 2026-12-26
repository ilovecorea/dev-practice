-- 7편: 정기예금의 약정이율과 해지 거래를 추가한다. DEPOSIT 사용자로 접속해 실행한다.

ALTER TABLE account ADD (
  term_month    NUMBER(3),
  contract_rate NUMBER(6,3)
);
COMMENT ON COLUMN account.term_month IS '계약기간(개월). 입출금이 자유로운 예금은 비어 있다';
COMMENT ON COLUMN account.contract_rate IS '개설일에 정한 약정이율(연 %). 입출금이 자유로운 예금은 비어 있다';

ALTER TABLE txn_history DROP CONSTRAINT ck_txn_org;
ALTER TABLE txn_history DROP CONSTRAINT ck_txn_type;
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_type
    CHECK (txn_type IN ('10', '11', '20', '21', '30', '31'));
ALTER TABLE txn_history ADD CONSTRAINT ck_txn_org CHECK (
       (txn_type IN ('10', '20', '30', '31') AND org_txn_no IS NULL)
    OR (txn_type IN ('11', '21') AND org_txn_no IS NOT NULL));
COMMENT ON COLUMN txn_history.txn_type IS '10 입금, 11 입금취소, 20 출금, 21 출금취소, 30 결산이자, 31 해지이자';

INSERT INTO product_rate VALUES ('201', 'A', 0, DATE '2026-01-01', 1.000);
INSERT INTO product_rate VALUES ('201', 'E', 0, DATE '2026-01-01', 0.500);
COMMIT;

SELECT product_code, rate_kind, term_month,
       TO_CHAR(apply_from, 'YYYY-MM-DD') AS apply_from, rate
  FROM product_rate
 WHERE product_code = '201'
 ORDER BY rate_kind, term_month, apply_from;
