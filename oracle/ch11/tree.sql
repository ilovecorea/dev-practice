BEGIN
  EXECUTE IMMEDIATE 'DROP TABLE product_group PURGE';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -942 THEN RAISE; END IF;
END;
/
CREATE TABLE product_group (
  group_code   VARCHAR2(10) CONSTRAINT product_group_pk PRIMARY KEY,
  parent_code  VARCHAR2(10) CONSTRAINT product_group_parent_fk REFERENCES product_group,
  group_name   VARCHAR2(30 CHAR) NOT NULL,
  sort_no      NUMBER(3) NOT NULL
);
INSERT INTO product_group (group_code, parent_code, group_name, sort_no)
SELECT 'DEP',      NULL,   '수신 상품',     1 FROM dual
UNION ALL SELECT 'FREE',     'DEP',  '자유 입출금',   1 FROM dual
UNION ALL SELECT 'FIXED',    'DEP',  '기간 예치',     2 FROM dual
UNION ALL SELECT 'SAVING',   'FREE', '저축예금',      1 FROM dual
UNION ALL SELECT 'CHECKING', 'FREE', '입출금 계좌',   2 FROM dual
UNION ALL SELECT 'TERM',     'FIXED','정기예금',      1 FROM dual
UNION ALL SELECT 'INSTALL',  'FIXED','정기적금',      2 FROM dual;
COMMIT;
