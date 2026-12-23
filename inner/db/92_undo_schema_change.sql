-- 9편 실습에서 바꾼 컬럼 길이를 처음대로 되돌린다. sysdba 로 실행한다.
alter session set container = ORCLPDB1;
delete from info.dw_account where acct_no = '11000000000006';
delete from core.account where acct_no = '11000000000006';
commit;
alter table core.account modify cust_name varchar2(50);
alter table info.dw_account modify cust_name varchar2(50);
-- 원장 컬럼을 바꿨으므로 조회 전용 DB의 구체화된 뷰를 다시 만든다.
drop materialized view replica.account_mv;
create materialized view replica.account_mv
  build immediate refresh complete on demand
  as select acct_no, cust_id, cust_name, product_cd, status, balance from core.account;
grant select on replica.account_mv to core;
