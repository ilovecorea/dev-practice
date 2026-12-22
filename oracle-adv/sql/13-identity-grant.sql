-- ID 열 오류로 끝난 가져오기를 되돌리고, Data Pump 작업 계정이 다른 스키마의 ID 열 시퀀스를 바꿀 수 있게 권한을 부여한다. sysdba로 실행한다.
alter session set container = ORCLPDB1;
drop user bank_new cascade;
grant alter any sequence to mig_admin;
