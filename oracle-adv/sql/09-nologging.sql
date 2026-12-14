-- 적재 테이블을 NOLOGGING으로 바꾸고 다이렉트 패스로 20만 건을 넣어, 리두 양이 줄어드는지 본다.
set serveroutput on
alter table txn_load nologging;
truncate table txn_load;
declare
  v_r0 number; v_r1 number;
  function redo return number is
    v number;
  begin
    select s.value into v from v$mystat s join v$statname n on n.statistic# = s.statistic#
     where n.name = 'redo size';
    return v;
  end;
begin
  v_r0 := redo;
  insert /*+ append */ into txn_load select * from txn where txn_id <= 200000;
  commit;
  v_r1 := redo;
  dbms_output.put_line('nologging + append: ' || round((v_r1 - v_r0) / 1048576, 1) || ' MB redo');
end;
/
alter table txn_load logging;
