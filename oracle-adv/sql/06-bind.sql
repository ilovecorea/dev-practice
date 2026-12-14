-- 같은 SQL을 바인드 변수 값 BRANCH 로 한 번, ONLINE 으로 두 번 실행하고, 자식 커서와 실행 계획을 본다.
set linesize 200 pagesize 100 feedback off verify off arraysize 1000
variable ch varchar2(10)
set autotrace traceonly statistics
exec :ch := 'BRANCH'
select /* lab06-bind */ txn_id, amount from txn_ch where channel = :ch;
exec :ch := 'ONLINE'
select /* lab06-bind */ txn_id, amount from txn_ch where channel = :ch;
select /* lab06-bind */ txn_id, amount from txn_ch where channel = :ch;
set autotrace off
col sql_id new_value v1
col is_bind_sensitive format a17
col is_bind_aware format a13
col is_shareable format a12
select sql_id, child_number, plan_hash_value, executions, buffer_gets,
       is_bind_sensitive, is_bind_aware, is_shareable
  from v$sql where sql_text like 'select /* lab06-bind */ txn_id%' order by child_number;
select * from table(dbms_xplan.display_cursor('&v1', null, 'BASIC +PEEKED_BINDS'));
