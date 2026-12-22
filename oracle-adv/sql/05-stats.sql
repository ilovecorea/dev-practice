-- 계좌 테이블과 고객 테이블의 옵티마이저 통계를 수집하고, 세 테이블의 행 수와 블록 수를 확인한다.
exec dbms_stats.gather_table_stats(user, 'ACCOUNT')
exec dbms_stats.gather_table_stats(user, 'CUSTOMER')
col table_name format a10
select table_name, num_rows, blocks, last_analyzed from user_tab_statistics order by table_name;
