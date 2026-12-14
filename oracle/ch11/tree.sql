DROP TABLE IF EXISTS product_group PURGE;
CREATE TABLE product_group (
  group_code   VARCHAR2(10) CONSTRAINT product_group_pk PRIMARY KEY,
  parent_code  VARCHAR2(10) CONSTRAINT product_group_parent_fk REFERENCES product_group,
  group_name   VARCHAR2(30 CHAR) NOT NULL,
  sort_no      NUMBER(3) NOT NULL
);
INSERT INTO product_group (group_code, parent_code, group_name, sort_no)
VALUES ('DEP',      NULL,   '수신 상품',     1),
       ('FREE',     'DEP',  '자유 입출금',   1),
       ('FIXED',    'DEP',  '기간 예치',     2),
       ('SAVING',   'FREE', '저축예금',      1),
       ('CHECKING', 'FREE', '입출금 계좌',   2),
       ('TERM',     'FIXED','정기예금',      1),
       ('INSTALL',  'FIXED','정기적금',      2);
COMMIT;
