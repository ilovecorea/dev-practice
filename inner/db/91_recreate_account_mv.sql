-- 9편. 원장 account 테이블의 컬럼 정의가 account_mv 와 달라지면 새로 고칠 때 ORA-32435 가 난다.
-- 바뀐 원장 컬럼에 맞춰 구체화된 뷰를 지우고 다시 만든다. replica 사용자로 실행한다.
drop materialized view account_mv;
create materialized view account_mv
  build immediate refresh complete on demand
  as select acct_no, cust_id, cust_name, product_cd, status, balance from core.account;
grant select on account_mv to core;
