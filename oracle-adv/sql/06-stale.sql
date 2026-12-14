-- 마지막 통계 수집 뒤의 변경량과, 통계가 오래되었는지(STALE_STATS)를 본다.
set linesize 200 pagesize 100 feedback off
col table_name format a10
select table_name, inserts, updates, deletes, timestamp
  from user_tab_modifications where table_name = 'TXN_CH';
select table_name, num_rows, last_analyzed, stale_stats
  from user_tab_statistics where table_name = 'TXN_CH';
