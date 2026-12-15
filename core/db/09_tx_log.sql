-- 거래 로그: 거래마다 요청과 결과를 한 행씩 남긴다. CORE로 접속해 실행한다.
CREATE TABLE tx_log (
    log_id         NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    guid           VARCHAR2(40)    NOT NULL,
    tx_code        VARCHAR2(6)     NOT NULL,
    channel        VARCHAR2(10)    NOT NULL,
    result_code    VARCHAR2(4)     NOT NULL,
    result_message VARCHAR2(200),
    request_body   VARCHAR2(4000),
    elapsed_ms     NUMBER(10)      NOT NULL,
    started_at     TIMESTAMP       NOT NULL,
    created_at     DATE DEFAULT SYSDATE NOT NULL
);
CREATE INDEX tx_log_guid_ix ON tx_log (guid);
