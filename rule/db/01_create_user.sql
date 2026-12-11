-- FREEPDB1에 실습용 사용자 RULEBOOK을 만든다. SYS로 접속해 실행한다.
-- 금융 업무 규정 실습 1편 "실습 환경 만들기" 절에서 쓴다. 모든 편의 실습보다 먼저 한 번 실행한다.
-- SYS 계정으로 실행한다(컨테이너 안에서 sqlplus -s / as sysdba).
ALTER SESSION SET CONTAINER = FREEPDB1;

-- 비밀번호는 실습용 값이다. 테이블은 users 테이블스페이스에 만든다
CREATE USER rulebook IDENTIFIED BY "rulebook123"
  DEFAULT TABLESPACE users
  QUOTA UNLIMITED ON users;

-- 접속하고 테이블, 시퀀스, 뷰, 프로시저를 만들 권한만 부여한다. 트리거 권한은 6편의 23번에서 더한다
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, CREATE VIEW, CREATE PROCEDURE TO rulebook;
