-- 통합 테스트용 고객, 계좌 테이블.
-- 고객: 고객 번호, 이름, 생년월일, 전화번호, 지점 코드
CREATE TABLE customer (
    cust_id    NUMBER(10)    PRIMARY KEY,
    name       VARCHAR2(50)  NOT NULL,
    birth_date DATE          NOT NULL,
    phone      VARCHAR2(13)  NOT NULL,
    branch_cd  VARCHAR2(3)   NOT NULL
);
-- 계좌: 계좌번호(지점-과목-일련번호), 고객 번호, 상품 코드(DDA 입출금, TDA 정기예금, ISA 적금), 개설일, 잔액(원)
CREATE TABLE account (
    account_no VARCHAR2(14)  PRIMARY KEY,
    cust_id    NUMBER(10)    NOT NULL REFERENCES customer (cust_id),
    product_cd VARCHAR2(3)   NOT NULL,
    open_date  DATE          NOT NULL,
    balance    NUMBER(15)    NOT NULL
);
