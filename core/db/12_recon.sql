-- 대사 결과 테이블. CORE로 접속해 실행한다.
CREATE TABLE recon_result (
    biz_date   CHAR(8)       NOT NULL,
    check_name VARCHAR2(30)  NOT NULL,
    target_key VARCHAR2(40)  NOT NULL,
    expected   NUMBER(18),
    actual     NUMBER(18),
    checked_at DATE DEFAULT SYSDATE NOT NULL
);
