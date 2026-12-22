-- 이행 실습에서 만든 대상 스키마 두 개, Data Pump 작업 계정, 디렉터리 객체를 지운다. sysdba로 실행한다. 덤프 파일은 따로 지운다.
alter session set container = ORCLPDB1;
drop user bank_new cascade;
drop user bank_bad cascade;
drop user mig_admin cascade;
drop directory mig_dir;
select count(*) remaining_users from dba_users where username in ('BANK_NEW', 'BANK_BAD', 'MIG_ADMIN');
