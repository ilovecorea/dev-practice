-- 9편. 원장 account 의 컬럼을 늘린 뒤 account_mv 의 컬럼 길이를 넘는 값이 들어오면,
-- 새로 고칠 때 ORA-12008 과 ORA-12899 가 발생한다. 26ai 에서는 컬럼 정의만 달라도 ORA-32435 가 발생한다.
-- 바뀐 원장 컬럼에 맞춰 구체화된 뷰를 지우고 다시 만든다. replica 사용자로 실행한다.
drop materialized view account_mv;
create materialized view account_mv
  build immediate refresh complete on demand
  as select acct_no, cust_id, cust_name, product_cd, status, balance from core.account;
grant select on account_mv to core;
