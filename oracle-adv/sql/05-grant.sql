-- 실습 계정이 DBMS_XPLAN.DISPLAY_CURSOR 로 실행 계획과 실행 통계를 볼 수 있게 동적 성능 뷰 조회 권한을 준다.
alter session set container = ORCLPDB1;
grant select on v_$session to bank;
grant select on v_$sql to bank;
grant select on v_$sql_plan to bank;
grant select on v_$sql_plan_statistics_all to bank;
