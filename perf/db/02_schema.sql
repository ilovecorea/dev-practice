-- 계좌 10만 개와 거래 내역 테이블을 만든다. PERF로 접속해 실행한다.
CREATE TABLE account (
  account_no  VARCHAR2(20)  PRIMARY KEY,
  owner_name  VARCHAR2(50)  NOT NULL,
  balance     NUMBER(15)    NOT NULL CHECK (balance >= 0),
  updated_at  TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL
);

CREATE TABLE transfer_log (
  transfer_id   NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  from_account  VARCHAR2(20) NOT NULL,
  to_account    VARCHAR2(20) NOT NULL,
  amount        NUMBER(15)   NOT NULL,
  created_at    TIMESTAMP    DEFAULT SYSTIMESTAMP NOT NULL
);

INSERT INTO account (account_no, owner_name, balance)
SELECT 'A' || LPAD(LEVEL, 9, '0'), '고객' || LEVEL, 1000000
FROM dual CONNECT BY LEVEL <= 100000;

COMMIT;
