CREATE TABLE str_test (b VARCHAR2(10 BYTE), c VARCHAR2(10 CHAR));
INSERT INTO str_test (b) VALUES ('가나다');
INSERT INTO str_test (b) VALUES ('가나다라');
INSERT INTO str_test (c) VALUES ('가나다라마바사아자차');
SELECT b, LENGTH(b), LENGTHB(b), c, LENGTH(c), LENGTHB(c) FROM str_test;
DROP TABLE str_test PURGE;
CREATE TABLE big_test (v VARCHAR2(4001));
