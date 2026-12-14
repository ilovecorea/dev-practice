-- 거래 테이블에 (계좌 번호, 거래 시각) 결합 인덱스를 만들고, 인덱스 통계를 확인한다.
set linesize 200 pagesize 100
create index txn_acct_at_ix on txn (account_no, txn_at);
col index_name for a16
select index_name, blevel, leaf_blocks, distinct_keys, num_rows, clustering_factor
  from user_indexes where table_name = 'TXN' order by index_name;
select num_rows, blocks from user_tables where table_name = 'TXN';
