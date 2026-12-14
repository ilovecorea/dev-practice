-- 1,000건을 한 건마다 COMMIT 할 때와 마지막에 한 번 COMMIT 할 때를 비교한다.
set linesize 200 pagesize 100 feedback off serveroutput on
declare
  function stat(p varchar2) return number is v number;
  begin
    select s.value into v from v$mystat s join v$statname n on n.statistic# = s.statistic# where n.name = p;
    return v;
  end;
  function waits return number is v number;
  begin
    select nvl(max(total_waits), 0) into v from v$session_event
     where sid = sys_context('userenv', 'sid') and event = 'log file sync';
    return v;
  end;
  procedure run(p_each boolean) is
    t0 number; c0 number; w0 number;
  begin
    t0 := dbms_utility.get_time; c0 := stat('user commits'); w0 := waits;
    for i in 1 .. 1000 loop
      update account set balance = balance + 1 where account_no = '110-' || lpad(i, 6, '0');
      if p_each then commit write wait; end if;
    end loop;
    commit write wait;
    dbms_output.put_line(case when p_each then 'each ' else 'once ' end
      || 'commits=' || (stat('user commits') - c0)
      || ' log_file_sync_waits=' || (waits - w0)
      || ' elapsed_ms=' || (dbms_utility.get_time - t0) * 10);
  end;
begin
  run(true);
  run(false);
end;
/
-- 실습으로 늘어난 잔액을 되돌린다(계좌마다 두 번 1원씩 더했다).
update account set balance = balance - 2;
commit;
