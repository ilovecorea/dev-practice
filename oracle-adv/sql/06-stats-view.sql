-- 실습 테이블의 테이블 통계와 열 통계(고유 값 수, 히스토그램)를 본다.
set linesize 200 pagesize 100 feedback off
col table_name format a10
col column_name format a14
col histogram format a15
col notes format a25
select table_name, num_rows, blocks, last_analyzed, stale_stats, notes
  from user_tab_statistics where table_name = 'TXN_CH';
select column_name, num_distinct, num_nulls, density, histogram, num_buckets, notes
  from user_tab_col_statistics
 where table_name = 'TXN_CH' and column_name in ('CHANNEL', 'TXN_AT', 'ACCOUNT_NO');
