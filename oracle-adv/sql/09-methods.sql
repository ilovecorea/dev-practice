-- 거래 20만 건을 네 가지 방법으로 적재 테이블에 넣고, 방법마다 걸린 시간과 리두, 언두 양을 비교한다.
set serveroutput on
declare
  type t_rows is table of txn%rowtype;
  v_rows t_rows;
  cursor c is select * from txn where txn_id <= 200000;
  v_t0 pls_integer;
  v_redo0 number; v_undo0 number;
  procedure snap(p_redo out number, p_undo out number) is
  begin
    select max(decode(n.name, 'redo size', s.value)),
           max(decode(n.name, 'undo change vector size', s.value))
      into p_redo, p_undo
      from v$mystat s join v$statname n on n.statistic# = s.statistic#
     where n.name in ('redo size', 'undo change vector size');
  end;
  procedure start_run is
  begin
    execute immediate 'truncate table txn_load';
    snap(v_redo0, v_undo0);
    v_t0 := dbms_utility.get_time;
  end;
  procedure end_run(p_name varchar2) is
    v_redo number; v_undo number; v_cnt number;
  begin
    commit;
    snap(v_redo, v_undo);
    select count(*) into v_cnt from txn_load;
    dbms_output.put_line(rpad(p_name, 22) || lpad(v_cnt, 8) || ' rows'
      || lpad(to_char((dbms_utility.get_time - v_t0) / 100, 'fm990.00'), 8) || ' s'
      || lpad(round((v_redo - v_redo0) / 1048576, 1), 8) || ' MB redo'
      || lpad(round((v_undo - v_undo0) / 1048576, 1), 8) || ' MB undo');
  end;
begin
  start_run;
  for r in c loop
    insert into txn_load values r;
  end loop;
  end_run('1 row-by-row');

  start_run;
  open c;
  loop
    fetch c bulk collect into v_rows limit 1000;
    exit when v_rows.count = 0;
    forall i in 1 .. v_rows.count
      insert into txn_load values v_rows(i);
  end loop;
  close c;
  end_run('2 forall 1000');

  start_run;
  insert into txn_load select * from txn where txn_id <= 200000;
  end_run('3 insert select');

  start_run;
  insert /*+ append */ into txn_load select * from txn where txn_id <= 200000;
  end_run('4 insert append');
end;
/
