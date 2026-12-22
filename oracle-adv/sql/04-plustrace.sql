-- SQL*Plus의 AUTOTRACE 를 실습 계정이 쓸 수 있게 PLUSTRACE 롤을 만들고 부여한다.
alter session set container = ORCLPDB1;
@?/sqlplus/admin/plustrce.sql
grant plustrace to bank;
