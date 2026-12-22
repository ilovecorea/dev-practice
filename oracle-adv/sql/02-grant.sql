-- 이번 실습에서 실습 계정이 조회할 동적 성능 뷰의 권한을 더한다.
alter session set container = ORCLPDB1;
grant select on v_$transaction to bank;
grant select on v_$session_event to bank;
