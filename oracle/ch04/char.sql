CREATE TABLE char_test (f CHAR(5), v VARCHAR2(5));
INSERT INTO char_test VALUES ('AB', 'AB');
SELECT '[' || f || ']' AS f, '[' || v || ']' AS v, LENGTH(f), LENGTH(v) FROM char_test;
SELECT COUNT(*) FROM char_test WHERE f = 'AB';
SELECT COUNT(*) FROM char_test WHERE v = 'AB ';
DROP TABLE char_test PURGE;
