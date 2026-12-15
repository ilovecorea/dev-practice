-- 5편: 상품별 이율 이력 테이블을 만든다. DEPOSIT 사용자로 접속해 실행한다.

CREATE TABLE product_rate (
  product_code CHAR(3)     NOT NULL,
  rate_kind    CHAR(1)     NOT NULL,
  term_month   NUMBER(3)   DEFAULT 0 NOT NULL,
  apply_from   DATE        NOT NULL,
  rate         NUMBER(6,3) NOT NULL,
  CONSTRAINT pk_product_rate PRIMARY KEY (product_code, rate_kind, term_month, apply_from),
  CONSTRAINT fk_rate_product FOREIGN KEY (product_code) REFERENCES product (product_code),
  CONSTRAINT ck_rate_kind CHECK (rate_kind IN ('B', 'A', 'E')),
  CONSTRAINT ck_rate_value CHECK (rate >= 0)
);

COMMENT ON TABLE product_rate IS '상품별 이율 이력';
COMMENT ON COLUMN product_rate.rate_kind IS 'B 기본이율, A 만기후이율, E 중도해지이율';
COMMENT ON COLUMN product_rate.term_month IS '예치기간(개월). 기간 구분이 없는 상품은 0';
COMMENT ON COLUMN product_rate.apply_from IS '이 이율을 적용하기 시작하는 날';
COMMENT ON COLUMN product_rate.rate IS '연이율(%)';

INSERT INTO product_rate VALUES ('101', 'B', 0,  DATE '2026-01-01', 0.100);
INSERT INTO product_rate VALUES ('101', 'B', 0,  DATE '2026-07-01', 0.200);
INSERT INTO product_rate VALUES ('201', 'B', 12, DATE '2026-01-01', 3.000);
INSERT INTO product_rate VALUES ('201', 'B', 12, DATE '2026-07-01', 2.800);
COMMIT;

SELECT product_code, rate_kind, term_month,
       TO_CHAR(apply_from, 'YYYY-MM-DD') AS apply_from, rate
  FROM product_rate
 ORDER BY product_code, rate_kind, term_month, apply_from;
