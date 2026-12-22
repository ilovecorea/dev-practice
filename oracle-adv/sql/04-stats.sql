-- 거래 테이블의 옵티마이저 통계를 수집하고, 수집한 행 수와 블록 수를 확인한다.
exec dbms_stats.gather_table_stats(user, 'TXN')
select num_rows, blocks, last_analyzed from user_tab_statistics where table_name = 'TXN';
