-- 함수 기반 인덱스를 만들면 생기는 숨은 가상 열과 그 열의 통계를 본다.
set linesize 200 pagesize 100
col column_name for a14
select column_name, hidden_column, virtual_column, num_distinct, last_analyzed
  from user_tab_cols where table_name = 'TXN' and hidden_column = 'YES';
