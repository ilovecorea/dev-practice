-- 두 조회를 UNION 으로 합친 SQL을 실행하고, DISPLAY_CURSOR 출력 끝에 SQL Analysis Report가 붙는지 본다.
set linesize 200 pagesize 100 feedback off verify off
set autotrace traceonly statistics
select /* lab05-union */ account_no from account where product_code = 'TERM'
union
select account_no from account where balance > 2000000;
set autotrace off
col sql_id new_value v1
select sql_id from v$sql where sql_text like 'select /* lab05-union */%';
select * from table(dbms_xplan.display_cursor('&v1', null, 'TYPICAL'));
