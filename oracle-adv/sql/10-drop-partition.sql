-- 2026년 1월 파티션을 지우면 글로벌 인덱스가 어떻게 되는지 보고, UPDATE INDEXES를 붙여 2월 파티션을 다시 지운다.
set linesize 150 pagesize 100
col index_name format a20
alter table txn_part drop partition for (timestamp '2026-01-15 00:00:00');
select index_name, status, orphaned_entries from user_indexes where table_name = 'TXN_PART' order by index_name;
insert into txn_part (txn_id, account_no, txn_type, amount, balance_after, txn_at, memo)
values (900002, '110-000001', 'DEPOSIT', 10000, 20000, timestamp '2026-12-15 10:00:00', 'unusable test');
alter index txn_part_id_ux rebuild;
alter table txn_part drop partition for (timestamp '2026-02-15 00:00:00') update indexes;
select index_name, status, orphaned_entries from user_indexes where table_name = 'TXN_PART' order by index_name;
select count(*) from txn_part;
