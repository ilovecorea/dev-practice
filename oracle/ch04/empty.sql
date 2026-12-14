CREATE TABLE memo_test (id NUMBER, memo VARCHAR2(20));
INSERT INTO memo_test VALUES (1, '');
INSERT INTO memo_test VALUES (2, NULL);
INSERT INTO memo_test VALUES (3, ' ');
SELECT id, memo, NVL(memo, '(NULL)') AS shown FROM memo_test ORDER BY id;
SELECT COUNT(*) FROM memo_test WHERE memo = '';
SELECT COUNT(*) FROM memo_test WHERE memo IS NULL;
DROP TABLE memo_test PURGE;
