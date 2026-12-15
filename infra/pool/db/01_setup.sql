-- FREEPDB1에 실습 사용자 INFRA를 만들고 dbms_session.sleep 실행 권한을 준다.
-- DB가 기동할 때마다 실행되므로, 이미 있으면 건너뛰도록 IF NOT EXISTS 를 쓴다.
ALTER SESSION SET CONTAINER = FREEPDB1;

CREATE USER IF NOT EXISTS infra IDENTIFIED BY "infra123"
  DEFAULT TABLESPACE users
  QUOTA UNLIMITED ON users;

GRANT CREATE SESSION TO infra;
GRANT EXECUTE ON sys.dbms_session TO infra;
