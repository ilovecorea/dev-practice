-- 3편: 거래 내역 테이블과 계좌별 거래 순번
ALTER TABLE account ADD (last_txn_seq NUMBER(7) DEFAULT 0 NOT NULL);

CREATE TABLE txn_history (
    txn_no        NUMBER(12)    NOT NULL,
    account_no    CHAR(11)      NOT NULL,
    txn_seq       NUMBER(7)     NOT NULL,
    biz_date      DATE          NOT NULL,
    txn_type      CHAR(2)       NOT NULL,
    channel       CHAR(2)       NOT NULL,
    amount        NUMBER(15)    NOT NULL,
    balance_after NUMBER(15)    NOT NULL,
    memo          VARCHAR2(60 CHAR),
    created_at    TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT pk_txn_history PRIMARY KEY (txn_no),
    CONSTRAINT uk_txn_account_seq UNIQUE (account_no, txn_seq),
    CONSTRAINT fk_txn_account FOREIGN KEY (account_no) REFERENCES account (account_no),
    CONSTRAINT ck_txn_type CHECK (txn_type IN ('10', '20')),
    CONSTRAINT ck_txn_channel CHECK (channel IN ('01', '02', '03')),
    CONSTRAINT ck_txn_amount CHECK (amount > 0),
    CONSTRAINT ck_txn_balance CHECK (balance_after >= 0)
);

CREATE INDEX ix_txn_biz_date ON txn_history (biz_date);

CREATE SEQUENCE txn_seq START WITH 1 NOCACHE;

COMMENT ON COLUMN txn_history.txn_type IS '10 입금, 20 출금';
COMMENT ON COLUMN txn_history.channel IS '01 창구, 02 자동화기기, 03 인터넷뱅킹';
