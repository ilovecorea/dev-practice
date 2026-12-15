CREATE TABLE tx_guid (
    guid          VARCHAR2(40)   PRIMARY KEY,
    tx_code       VARCHAR2(6)    NOT NULL,
    result_code   VARCHAR2(4)    NOT NULL,
    response_body VARCHAR2(4000),
    created_at    DATE DEFAULT SYSDATE NOT NULL
);
