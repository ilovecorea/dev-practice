-- 이행한 테이블의 통계 정보를 수집한다. TOBE로 접속해 실행한다.
SET TIMING ON
EXEC DBMS_STATS.GATHER_SCHEMA_STATS(ownname => 'TOBE', cascade => TRUE)
