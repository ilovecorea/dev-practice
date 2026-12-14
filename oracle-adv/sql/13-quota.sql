-- Data Pump 작업 계정이 작업 테이블(마스터 테이블)을 만들 수 있게 USERS 테이블스페이스 할당량을 준다. sysdba로 실행한다.
alter session set container = FREEPDB1;
alter user mig_admin quota 100m on users;
