-- 6편: 키를 바꿔도 데이터가 남아야 하므로, 테이블이 없을 때만 만든다.
CREATE TABLE IF NOT EXISTS customer (
    login_id    VARCHAR(20)  PRIMARY KEY,
    password    VARCHAR(200) NOT NULL,   -- 5편: PBKDF2 해시값(솔트와 반복 횟수 포함)
    name        VARCHAR(50)  NOT NULL,
    phone       VARCHAR(20)  NOT NULL,
    fail_count  INT          DEFAULT 0 NOT NULL -- 4편: 비밀번호 입력 오류 횟수
);

CREATE TABLE IF NOT EXISTS account (
    acct_idx    CHAR(64)     PRIMARY KEY, -- 5편: 계좌번호 검색용 HMAC 값
    acct_enc    VARCHAR(200) NOT NULL,    -- 5편: ARIA-256-GCM으로 암호화한 계좌번호
    login_id    VARCHAR(20)  NOT NULL REFERENCES customer(login_id),
    product     VARCHAR(30)  NOT NULL,
    balance     DECIMAL(18)  NOT NULL
);
