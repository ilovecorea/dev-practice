-- 거래 테이블과 같은 구조의 빈 적재 테이블을 만든다(인덱스 없음).
create table txn_load as select * from txn where 1 = 0;
select table_name, logging from user_tables where table_name = 'TXN_LOAD';
