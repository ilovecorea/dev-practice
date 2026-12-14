-- 실습 계정이 자기 세션의 통계(리두, 언두 양)와 병렬 실행 통계, 병렬 관련 파라미터를 볼 수 있게 조회 권한을 준다.
alter session set container = FREEPDB1;
grant select on v_$mystat to bank;
grant select on v_$statname to bank;
grant select on v_$pq_sesstat to bank;
grant select on v_$parameter to bank;
