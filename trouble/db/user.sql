-- 8편: 실습 사용자 bank 를 PDB(ORCLPDB1)에 만든다. 컨테이너를 처음 띄운 뒤 SYS로 한 번 실행한다.
-- docker exec -i trouble-oracle sqlplus -s / as sysdba < db/user.sql
ALTER SESSION SET CONTAINER = ORCLPDB1;
CREATE USER bank IDENTIFIED BY bank DEFAULT TABLESPACE users QUOTA UNLIMITED ON users;
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO bank;
EXIT
