-- 계좌 일련번호를 만드는 두 방식: 시퀀스와 채번 테이블. CORE로 접속해 실행한다.
CREATE SEQUENCE account_seq START WITH 1 INCREMENT BY 1 CACHE 20;

CREATE TABLE numbering (
  num_name  VARCHAR2(20)  NOT NULL,
  num_key   VARCHAR2(20)  NOT NULL,
  last_no   NUMBER(10)    NOT NULL,
  CONSTRAINT numbering_pk PRIMARY KEY (num_name, num_key)
);

INSERT INTO numbering (num_name, num_key, last_no) VALUES ('ACCOUNT', '200-01', 0);
COMMIT;
