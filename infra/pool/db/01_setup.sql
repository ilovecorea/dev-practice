-- ORCLPDB1에 실습 사용자 INFRA를 만들고 dbms_session.sleep 실행 권한을 준다.
-- 데이터베이스를 처음 만들 때 한 번만 실행된다(compose.yaml 에서 /opt/oracle/scripts/setup 에 연결).
ALTER SESSION SET CONTAINER = ORCLPDB1;

CREATE USER infra IDENTIFIED BY "infra123"
  DEFAULT TABLESPACE users
  QUOTA UNLIMITED ON users;

GRANT CREATE SESSION TO infra;
GRANT EXECUTE ON sys.dbms_session TO infra;
