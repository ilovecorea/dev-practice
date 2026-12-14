-- 거래 테이블과 같은 데이터를 거래 시각 기준 월별 인터벌 파티션 테이블에 넣고, 파티션별 행 수를 본다.
set linesize 150 pagesize 100
col partition_name format a16
col high_value format a40
create table txn_part
partition by range (txn_at) interval (numtoyminterval(1, 'MONTH'))
(partition p_before_2026 values less than (timestamp '2026-01-01 00:00:00'))
as select * from txn;
exec dbms_stats.gather_table_stats(user, 'TXN_PART')
select partition_name, high_value, num_rows, blocks
from user_tab_partitions where table_name = 'TXN_PART' order by partition_position;
