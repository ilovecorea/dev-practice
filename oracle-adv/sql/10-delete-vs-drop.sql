-- 한 달 치 거래를 DELETE로 지울 때와 DROP PARTITION으로 지울 때의 시간과 리두 양을 비교한다.
set serveroutput on
declare
  v_t0 pls_integer; v_r0 number; v_cnt number;
  function redo return number is
    v number;
  begin
    select s.value into v from v$mystat s join v$statname n on n.statistic# = s.statistic#
     where n.name = 'redo size';
    return v;
  end;
  procedure report(p_name varchar2) is
  begin
    dbms_output.put_line(rpad(p_name, 26) || lpad(v_cnt, 7) || ' rows'
      || lpad(to_char((dbms_utility.get_time - v_t0) / 100, 'fm990.00'), 7) || ' s'
      || lpad(round((redo - v_r0) / 1024), 8) || ' KB redo');
  end;
begin
  v_r0 := redo; v_t0 := dbms_utility.get_time;
  delete from txn_part where txn_at >= timestamp '2026-03-01 00:00:00' and txn_at < timestamp '2026-04-01 00:00:00';
  v_cnt := sql%rowcount;
  commit;
  report('delete 2026-03');

  select count(*) into v_cnt from txn_part partition for (timestamp '2026-04-15 00:00:00');
  v_r0 := redo; v_t0 := dbms_utility.get_time;
  execute immediate q'[alter table txn_part drop partition for (timestamp '2026-04-15 00:00:00') update indexes]';
  report('drop partition 2026-04');
end;
/
