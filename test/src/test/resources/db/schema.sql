CREATE TABLE customer (
    cust_id    NUMBER(10)    PRIMARY KEY,
    name       VARCHAR2(50)  NOT NULL,
    birth_date DATE          NOT NULL,
    phone      VARCHAR2(13)  NOT NULL,
    branch_cd  VARCHAR2(3)   NOT NULL
);
CREATE TABLE account (
    account_no VARCHAR2(14)  PRIMARY KEY,
    cust_id    NUMBER(10)    NOT NULL REFERENCES customer (cust_id),
    product_cd VARCHAR2(3)   NOT NULL,
    open_date  DATE          NOT NULL,
    balance    NUMBER(15)    NOT NULL
);
