-- 마지막 파티션 범위 밖인 2027년 1월 거래를 넣으면 파티션이 자동으로 만들어지는지 본다.
set linesize 150 pagesize 100
col partition_name format a16
col high_value format a40
insert into txn_part (txn_id, account_no, txn_type, amount, balance_after, txn_at, memo)
values (900001, '110-000001', 'DEPOSIT', 10000, 10000, timestamp '2027-01-05 10:00:00', 'interval test');
commit;
select partition_name, high_value, interval from user_tab_partitions
where table_name = 'TXN_PART' and partition_position >= 13 order by partition_position;
