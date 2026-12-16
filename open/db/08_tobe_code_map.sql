-- 코드 매핑 정의를 TOBE에 테이블로 만들고, 상품 기준 정보를 넣는다. TOBE로 접속해 실행한다.
CREATE TABLE code_map (
  code_group  VARCHAR2(10)  NOT NULL,
  asis_code   VARCHAR2(5)   NOT NULL,
  tobe_code   VARCHAR2(20)  NOT NULL,
  remark      VARCHAR2(100),
  CONSTRAINT pk_code_map PRIMARY KEY (code_group, asis_code)
);

SET FEEDBACK OFF
INSERT INTO code_map VALUES ('CUST_TP', '1',   'PERSON',      '개인');
INSERT INTO code_map VALUES ('CUST_TP', '2',   'CORP',        '법인');
INSERT INTO code_map VALUES ('PRD_CD',  '101', 'DEMAND01',    '보통예금');
INSERT INTO code_map VALUES ('PRD_CD',  '201', 'TIME01',      '정기예금');
INSERT INTO code_map VALUES ('PRD_CD',  '301', 'INSTALL01',   '정기적금');
INSERT INTO code_map VALUES ('ACCT_ST', '1',   'ACTIVE',      '정상');
INSERT INTO code_map VALUES ('ACCT_ST', '8',   'SUSPENDED',   '지급정지');
INSERT INTO code_map VALUES ('ACCT_ST', '9',   'CLOSED',      '해지');
INSERT INTO code_map VALUES ('TRX_CD',  '10',  'DEPOSIT',     '입금');
INSERT INTO code_map VALUES ('TRX_CD',  '20',  'WITHDRAW',    '출금');

INSERT INTO product VALUES ('DEMAND01',  '보통예금', 'DEMAND');
INSERT INTO product VALUES ('TIME01',    '정기예금', 'TIME');
INSERT INTO product VALUES ('INSTALL01', '정기적금', 'INSTALLMENT');
COMMIT;
SET FEEDBACK ON

SET LINESIZE 100 PAGESIZE 100 TAB OFF
COLUMN code_group FORMAT A10
COLUMN asis_code FORMAT A9
COLUMN tobe_code FORMAT A10
COLUMN remark FORMAT A10
SELECT code_group, asis_code, tobe_code, remark FROM code_map ORDER BY code_group, asis_code;
COLUMN product_code FORMAT A12
COLUMN product_name FORMAT A12
SELECT * FROM product ORDER BY product_code;
