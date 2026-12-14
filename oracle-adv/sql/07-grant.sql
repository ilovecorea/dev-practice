-- 실습 계정이 SQL 작업 영역(해시 조인, 정렬)의 실행 방식을 볼 수 있게 조회 권한을 준다.
alter session set container = FREEPDB1;
grant select on v_$sql_workarea to bank;
