-- RULEBOOK에 트리거를 만들 권한을 부여한다. SYS로 접속해 실행한다.
-- 금융 업무 규정 실습 6편 "트리거 생성 권한 부여하기" 절에서 쓴다. 24번보다 먼저 실행한다.
-- 01번에서는 트리거 권한을 부여하지 않았으므로 여기서 더한다.
ALTER SESSION SET CONTAINER = FREEPDB1;

GRANT CREATE TRIGGER TO rulebook;
