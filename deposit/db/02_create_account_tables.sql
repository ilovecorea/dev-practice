-- 2편: 상품, 고객, 계좌 원장 테이블을 만든다. DEPOSIT 사용자로 접속해 실행한다.

CREATE TABLE product (
  product_code   CHAR(3)       NOT NULL,
  product_name   VARCHAR2(50)  NOT NULL,
  deposit_type   CHAR(1)       NOT NULL,
  min_term_month NUMBER(3),
  max_term_month NUMBER(3),
  sale_yn        CHAR(1)       DEFAULT 'Y' NOT NULL,
  CONSTRAINT pk_product PRIMARY KEY (product_code),
  CONSTRAINT ck_product_type CHECK (deposit_type IN ('D', 'T', 'S')),
  CONSTRAINT ck_product_sale CHECK (sale_yn IN ('Y', 'N'))
);

CREATE TABLE customer (
  customer_no    NUMBER(10)     NOT NULL,
  customer_name  VARCHAR2(100)  NOT NULL,
  real_name_type CHAR(2)        NOT NULL,
  real_name_enc  RAW(64)        NOT NULL,
  real_name_mac  RAW(32)        NOT NULL,
  address        VARCHAR2(200)  NOT NULL,
  phone          VARCHAR2(20)   NOT NULL,
  email          VARCHAR2(100),
  cdd_date       DATE           NOT NULL,
  cdd_due_date   DATE           NOT NULL,
  created_at     DATE           DEFAULT SYSDATE NOT NULL,
  CONSTRAINT pk_customer PRIMARY KEY (customer_no),
  CONSTRAINT uk_customer_real_name UNIQUE (real_name_type, real_name_mac),
  CONSTRAINT ck_customer_rn_type CHECK (real_name_type IN ('01', '02', '03', '04'))
);

CREATE TABLE account (
  account_no     CHAR(11)    NOT NULL,
  customer_no    NUMBER(10)  NOT NULL,
  product_code   CHAR(3)     NOT NULL,
  status         CHAR(1)     DEFAULT 'A' NOT NULL,
  balance        NUMBER(15)  DEFAULT 0 NOT NULL,
  open_date      DATE        NOT NULL,
  maturity_date  DATE,
  close_date     DATE,
  last_txn_date  DATE,
  CONSTRAINT pk_account PRIMARY KEY (account_no),
  CONSTRAINT fk_account_customer FOREIGN KEY (customer_no) REFERENCES customer (customer_no),
  CONSTRAINT fk_account_product FOREIGN KEY (product_code) REFERENCES product (product_code),
  CONSTRAINT ck_account_status CHECK (status IN ('A', 'C')),
  CONSTRAINT ck_account_balance CHECK (balance >= 0)
);

CREATE INDEX ix_account_customer ON account (customer_no);

CREATE SEQUENCE customer_seq START WITH 1 NOCACHE;
CREATE SEQUENCE account_seq START WITH 1 NOCACHE;

INSERT INTO product VALUES ('101', '보통예금', 'D', NULL, NULL, 'Y');
INSERT INTO product VALUES ('201', '정기예금', 'T', 1, 36, 'Y');
INSERT INTO product VALUES ('301', '정기적금', 'S', 6, 36, 'Y');
COMMIT;
