-- 업무 시나리오 테스트용 테이블. 계좌에 상태와 금리를 두고, 거래마다 거래 내역을 남긴다.
CREATE TABLE customer (
    cust_id    NUMBER(10)    PRIMARY KEY,
    name       VARCHAR2(50)  NOT NULL
);
CREATE TABLE account (
    account_no VARCHAR2(14)  PRIMARY KEY,
    cust_id    NUMBER(10)    NOT NULL REFERENCES customer (cust_id),
    product_cd VARCHAR2(3)   NOT NULL,
    open_date  DATE          NOT NULL,
    rate       NUMBER(6, 5)  NOT NULL,
    balance    NUMBER(15)    NOT NULL,
    status     VARCHAR2(3)   NOT NULL,
    close_date DATE
);
CREATE TABLE tx_history (
    tx_id      NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_no VARCHAR2(14)  NOT NULL REFERENCES account (account_no),
    tx_type    VARCHAR2(3)   NOT NULL,
    amount     NUMBER(15)    NOT NULL,
    tx_date    DATE          NOT NULL
);
CREATE SEQUENCE acct_seq;
INSERT INTO customer VALUES (1, '고객000001');
