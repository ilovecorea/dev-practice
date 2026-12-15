-- 8편: 정기적금의 월저축금과 회차별 납입 내역을 추가한다. DEPOSIT 사용자로 접속해 실행한다.

ALTER TABLE account ADD (monthly_amount NUMBER(15));
COMMENT ON COLUMN account.monthly_amount IS '정기적금의 월저축금. 다른 예금은 비어 있다';

CREATE TABLE installment_payment (
  account_no  CHAR(11)     NOT NULL,
  round_no    NUMBER(3)    NOT NULL,
  due_date    DATE         NOT NULL,
  paid_date   DATE         NOT NULL,
  amount      NUMBER(15)   NOT NULL,
  txn_no      NUMBER(12)   NOT NULL,
  CONSTRAINT pk_installment_payment PRIMARY KEY (account_no, round_no),
  CONSTRAINT fk_installment_account FOREIGN KEY (account_no) REFERENCES account (account_no),
  CONSTRAINT fk_installment_txn FOREIGN KEY (txn_no) REFERENCES txn_history (txn_no),
  CONSTRAINT ck_installment_round CHECK (round_no >= 1),
  CONSTRAINT ck_installment_amount CHECK (amount > 0)
);
COMMENT ON TABLE installment_payment IS '정기적금 회차별 납입 내역';
COMMENT ON COLUMN installment_payment.due_date IS '약정일. 개설일에 (회차 - 1)개월을 더한 날';
COMMENT ON COLUMN installment_payment.paid_date IS '실제로 입금한 영업일';

INSERT INTO product_rate VALUES ('301', 'B', 12, DATE '2026-01-01', 3.500);
INSERT INTO product_rate VALUES ('301', 'A', 0, DATE '2026-01-01', 1.000);
INSERT INTO product_rate VALUES ('301', 'E', 0, DATE '2026-01-01', 1.500);
COMMIT;

SELECT product_code, rate_kind, term_month,
       TO_CHAR(apply_from, 'YYYY-MM-DD') AS apply_from, rate
  FROM product_rate
 WHERE product_code = '301'
 ORDER BY rate_kind, term_month, apply_from;
