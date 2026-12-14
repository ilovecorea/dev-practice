CREATE TABLE num_test (amt NUMBER(15), rate NUMBER(5,3));
INSERT INTO num_test (amt, rate) VALUES (1234.5, 3.4567);
SELECT amt, rate FROM num_test;
INSERT INTO num_test (rate) VALUES (123.4);
INSERT INTO num_test (amt) VALUES (1234567890123456);
DROP TABLE num_test PURGE;
