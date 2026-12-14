-- 행을 모두 지운 뒤 일반 INSERT와 다이렉트 패스 INSERT가 빈 블록을 다시 쓰는지 본다.
set linesize 120
truncate table txn_load;
insert into txn_load select * from txn where txn_id <= 100000;
commit;
select 'first' method, blocks from user_segments where segment_name = 'TXN_LOAD';
delete from txn_load;
commit;
insert into txn_load select * from txn where txn_id <= 100000;
commit;
select 'conventional' method, blocks from user_segments where segment_name = 'TXN_LOAD';
delete from txn_load;
commit;
insert /*+ append */ into txn_load select * from txn where txn_id <= 100000;
commit;
select 'append' method, blocks from user_segments where segment_name = 'TXN_LOAD';
