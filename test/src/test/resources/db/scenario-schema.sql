-- 업무 시나리오 테스트용 테이블. 계좌에 상태와 금리를 두고, 거래마다 거래 내역을 남긴다.
CREATE TABLE customer (
    cust_id    NUMBER(10)    PRIMARY KEY,
    name       VARCHAR2(50)  NOT NULL
);
-- status: ACT 정상, CLS 해지. rate: 연이율(0.035는 연 3.5%). close_date: 해지일, 해지 전에는 비어 있다.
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
-- tx_type: OPN 개설, DEP 입금, WDR 출금, INT 이자, CLS 해지
CREATE TABLE tx_history (
    tx_id      NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_no VARCHAR2(14)  NOT NULL REFERENCES account (account_no),
    tx_type    VARCHAR2(3)   NOT NULL,
    amount     NUMBER(15)    NOT NULL,
    tx_date    DATE          NOT NULL
);
-- 계좌 일련번호를 매기는 시퀀스와, 시나리오에서 쓰는 고객 한 명
CREATE SEQUENCE acct_seq;
INSERT INTO customer VALUES (1, '고객000001');
