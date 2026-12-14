-- 파티션 테이블에 로컬 인덱스(계좌 번호, 거래 시각)와 글로벌 인덱스(거래 번호)를 만들고, 인덱스의 파티션 구성을 본다.
set linesize 150 pagesize 100
col index_name format a20
create index txn_part_acct_ix on txn_part (account_no, txn_at) local;
create unique index txn_part_id_ux on txn_part (txn_id);
select index_name, partitioned, status from user_indexes where table_name = 'TXN_PART' order by index_name;
select index_name, count(*) partitions from user_ind_partitions
where index_name = 'TXN_PART_ACCT_IX' group by index_name;
