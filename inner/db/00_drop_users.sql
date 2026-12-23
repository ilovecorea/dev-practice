-- 실습 사용자와 그 안의 테이블을 모두 지운다. sysdba 로 CDB 에 접속해 실행한다.
-- 처음부터 다시 실습하거나, 통합 테스트를 로컬 19c 에서 실행할 때 쓴다. 지운 뒤 01~06 을 다시 실행한다.
-- 사용자가 없으면 ORA-01918 이 나오고, 다음 문장으로 넘어간다.
alter session set container = ORCLPDB1;
drop user replica cascade;
drop user info cascade;
drop user core cascade;
alter session set container = CDB$ROOT;
drop user c##cdc cascade;
