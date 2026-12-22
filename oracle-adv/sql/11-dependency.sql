-- 패키지가 의존하는 객체를 보고, 거래 테이블에 열을 추가할 때와 패키지가 쓰는 메모 열의 길이를 바꿀 때 패키지 본문의 상태를 본다.
set linesize 150 pagesize 100
col name format a10
col referenced_name format a15
col object_name format a12
select name, type, referenced_name, referenced_type from user_dependencies
where name = 'ACCT_PKG' and referenced_owner = 'BANK' order by type, referenced_name;
select object_name, object_type, status from user_objects where object_name = 'ACCT_PKG';
alter table txn add (channel varchar2(10));
select object_name, object_type, status from user_objects where object_name = 'ACCT_PKG';
alter table txn modify (memo varchar2(200 char));
select object_name, object_type, status from user_objects where object_name = 'ACCT_PKG';
exec acct_pkg.transfer('110-000001', '110-000002', 1000)
select object_name, object_type, status from user_objects where object_name = 'ACCT_PKG';
rollback;
