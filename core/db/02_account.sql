-- 계좌 원장 테이블을 만들고 시험용 계좌 두 개를 넣는다. CORE로 접속해 실행한다.
CREATE TABLE account (
  account_no   VARCHAR2(20)  PRIMARY KEY,
  holder_name  VARCHAR2(50)  NOT NULL,
  balance      NUMBER(18)    DEFAULT 0 NOT NULL,
  updated_at   DATE          DEFAULT SYSDATE NOT NULL
);

INSERT INTO account (account_no, holder_name, balance) VALUES ('100-01-000001', '김하나', 500000);
INSERT INTO account (account_no, holder_name, balance) VALUES ('100-01-000002', '이두리', 1200000);
COMMIT;
