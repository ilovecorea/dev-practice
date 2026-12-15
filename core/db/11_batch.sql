-- 일괄 배치 실습: 일말 잔액 테이블, 배치 실행 이력, 대량 계좌. CORE로 접속해 실행한다.
CREATE TABLE daily_balance (
    biz_date   CHAR(8)      NOT NULL,
    account_no VARCHAR2(20) NOT NULL,
    balance    NUMBER(18)   NOT NULL,
    CONSTRAINT daily_balance_pk PRIMARY KEY (biz_date, account_no)
);

CREATE TABLE batch_run (
    job_name   VARCHAR2(30)  NOT NULL,
    biz_date   CHAR(8)       NOT NULL,
    part_no    NUMBER(3)     NOT NULL,
    from_key   VARCHAR2(20)  NOT NULL,
    to_key     VARCHAR2(20)  NOT NULL,
    status     VARCHAR2(10)  NOT NULL CHECK (status IN ('RUNNING', 'COMPLETED', 'FAILED')),
    last_key   VARCHAR2(20),
    processed  NUMBER(10)    DEFAULT 0 NOT NULL,
    started_at TIMESTAMP     NOT NULL,
    ended_at   TIMESTAMP,
    error_msg  VARCHAR2(200 CHAR),
    CONSTRAINT batch_run_pk PRIMARY KEY (job_name, biz_date, part_no)
);

-- 배치용 계좌 100,000개: 900번 지점. 1편 형식(검증 숫자 없음)으로 만든다.
INSERT INTO account (account_no, holder_name, balance)
SELECT '900-01-' || LPAD(LEVEL, 6, '0'), '배치' || LEVEL, LEVEL * 10
FROM dual CONNECT BY LEVEL <= 100000;
COMMIT;
