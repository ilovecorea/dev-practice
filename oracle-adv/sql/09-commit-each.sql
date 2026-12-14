-- 거래 20만 건을 한 건씩 넣고 건마다 커밋해, 걸린 시간과 리두 양, 커밋 횟수를 본다.
set serveroutput on
truncate table txn_load;
declare
  v_t0 pls_integer;
  v_r0 number; v_r1 number; v_w0 number; v_w1 number;
  procedure snap(p_redo out number, p_wait out number) is
  begin
    select max(decode(n.name, 'redo size', s.value)),
           max(decode(n.name, 'user commits', s.value))
      into p_redo, p_wait
      from v$mystat s join v$statname n on n.statistic# = s.statistic#
     where n.name in ('redo size', 'user commits');
  end;
begin
  snap(v_r0, v_w0);
  v_t0 := dbms_utility.get_time;
  for r in (select * from txn where txn_id <= 200000) loop
    insert into txn_load values r;
    commit;
  end loop;
  snap(v_r1, v_w1);
  dbms_output.put_line('row-by-row + commit  ' || ((dbms_utility.get_time - v_t0) / 100) || ' s  '
    || round((v_r1 - v_r0) / 1048576, 1) || ' MB redo  ' || (v_w1 - v_w0) || ' commits');
end;
/
