-- 실습 계정이 자기 세션의 통계(하드 파스 횟수)를 볼 수 있게 조회 권한을 준다.
alter session set container = FREEPDB1;
grant select on v_$mystat to bank;
grant select on v_$statname to bank;
