CREATE TABLE tx_history (
    history_id    NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    guid          VARCHAR2(40)  NOT NULL,
    tx_code       VARCHAR2(6)   NOT NULL,
    account_no    VARCHAR2(20)  NOT NULL REFERENCES account (account_no),
    dc_type       CHAR(1)       NOT NULL CHECK (dc_type IN ('D', 'W')),
    amount        NUMBER(18)    NOT NULL CHECK (amount > 0),
    balance_after NUMBER(18)    NOT NULL,
    memo          VARCHAR2(30),
    created_at    DATE DEFAULT SYSDATE NOT NULL
);
