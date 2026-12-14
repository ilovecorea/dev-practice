-- 이행용 디렉터리 객체와 Data Pump 작업 계정을 만든다. sysdba로 실행한다.
alter session set container = FREEPDB1;
create directory mig_dir as '/opt/oracle/oradata/mig';
create user mig_admin identified by Mig_123;
grant create session, datapump_exp_full_database, datapump_imp_full_database to mig_admin;
grant read, write on directory mig_dir to mig_admin;
