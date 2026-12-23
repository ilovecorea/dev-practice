-- 7편: PERF 사용자가 자기 세션의 통계와 대기 이벤트를 읽을 수 있게 한다. SYS로 접속해 실행한다.
ALTER SESSION SET CONTAINER = ORCLPDB1;
GRANT SELECT ON v_$mystat TO perf;
GRANT SELECT ON v_$statname TO perf;
GRANT SELECT ON v_$session_event TO perf;
-- 실행 계획과 실제 처리 건수를 DBMS_XPLAN.DISPLAY_CURSOR로 읽을 수 있게 한다.
GRANT SELECT ON v_$session TO perf;
GRANT SELECT ON v_$sql TO perf;
GRANT SELECT ON v_$sql_plan TO perf;
GRANT SELECT ON v_$sql_plan_statistics_all TO perf;
