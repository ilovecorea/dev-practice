-- 새 시스템(TOBE)의 테이블. 날짜는 DATE, 상태는 영문 코드이고, 제약 조건으로 값을 검사한다.
CREATE TABLE product (
  product_code  VARCHAR2(10)  NOT NULL,
  product_name  VARCHAR2(100) NOT NULL,
  product_type  VARCHAR2(20)  NOT NULL,
  CONSTRAINT pk_product PRIMARY KEY (product_code),
  CONSTRAINT ck_product_type CHECK (product_type IN ('DEMAND', 'TIME', 'INSTALLMENT'))
);

CREATE TABLE customer (
  customer_id     NUMBER(10)    NOT NULL,
  customer_name   VARCHAR2(100) NOT NULL,
  birth_date      DATE,
  customer_type   VARCHAR2(10)  NOT NULL,
  registered_on   DATE          NOT NULL,
  legacy_cust_no  CHAR(10)      NOT NULL,
  CONSTRAINT pk_customer PRIMARY KEY (customer_id),
  CONSTRAINT uk_customer_legacy UNIQUE (legacy_cust_no),
  CONSTRAINT ck_customer_type CHECK (customer_type IN ('PERSON', 'CORP'))
);

CREATE TABLE account (
  account_no    VARCHAR2(14) NOT NULL,
  customer_id   NUMBER(10)   NOT NULL,
  product_code  VARCHAR2(10) NOT NULL,
  status        VARCHAR2(10) NOT NULL,
  opened_on     DATE         NOT NULL,
  closed_on     DATE,
  balance       NUMBER(18)   NOT NULL,
  branch_code   VARCHAR2(4)  NOT NULL,
  CONSTRAINT pk_account PRIMARY KEY (account_no),
  CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
  CONSTRAINT fk_account_product FOREIGN KEY (product_code) REFERENCES product (product_code),
  CONSTRAINT ck_account_status CHECK (status IN ('ACTIVE', 'SUSPENDED', 'CLOSED')),
  CONSTRAINT ck_account_balance CHECK (balance >= 0)
);

CREATE TABLE account_transaction (
  account_no     VARCHAR2(14) NOT NULL,
  seq            NUMBER(9)    NOT NULL,
  transacted_at  DATE         NOT NULL,
  type           VARCHAR2(10) NOT NULL,
  amount         NUMBER(18)   NOT NULL,
  balance_after  NUMBER(18)   NOT NULL,
  cancelled      CHAR(1)      DEFAULT 'N' NOT NULL,
  CONSTRAINT pk_account_transaction PRIMARY KEY (account_no, seq),
  CONSTRAINT fk_transaction_account FOREIGN KEY (account_no) REFERENCES account (account_no),
  CONSTRAINT ck_transaction_type CHECK (type IN ('DEPOSIT', 'WITHDRAW', 'INTEREST')),
  CONSTRAINT ck_transaction_amount CHECK (amount > 0),
  CONSTRAINT ck_transaction_cancelled CHECK (cancelled IN ('Y', 'N'))
);
