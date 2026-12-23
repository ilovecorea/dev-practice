-- 실습용 DB 사용자 LOAN, DEPOSIT, CUST와 그 안의 테이블을 모두 지운다. SYS로 접속해 실행한다.
-- 처음부터 다시 실습하거나, 통합 테스트를 로컬 19c에서 실행할 때 쓴다. 지운 뒤 README의 DB 준비 SQL을 다시 실행한다.
-- 사용자가 없으면 ORA-01918이 나오고, 다음 문장으로 넘어간다.
ALTER SESSION SET CONTAINER = ORCLPDB1;
DROP USER loan CASCADE;
DROP USER deposit CASCADE;
DROP USER cust CASCADE;
