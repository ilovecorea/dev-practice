-- 거래 1만 건을 한 건씩 조회하면서, 값을 SQL 문장에 붙인 경우와 바인드 변수로 넘긴 경우의 하드 파스 횟수와 시간을 비교한다.
set serveroutput on feedback off
declare
  v_amount number;
  function hard_parses return number is
    n number;
  begin
    select m.value into n from v$mystat m join v$statname s on s.statistic# = m.statistic#
     where s.name = 'parse count (hard)';
    return n;
  end;
  procedure run(p_bind boolean) is
    v_start number := hard_parses;
    v_t0    number := dbms_utility.get_time;
  begin
    for i in 1 .. 10000 loop
      if p_bind then
        execute immediate 'select /* lab06-parse */ amount from txn where txn_id = :id'
          into v_amount using i;
      else
        execute immediate 'select /* lab06-parse */ amount from txn where txn_id = ' || i
          into v_amount;
      end if;
    end loop;
    dbms_output.put_line(case when p_bind then 'bind   ' else 'literal' end
      || ' hard parses = ' || (hard_parses - v_start)
      || ', elapsed = ' || (dbms_utility.get_time - v_t0) / 100 || 's');
  end;
begin
  run(false);
  run(true);
end;
/
select count(*) as cursors from v$sql where sql_text like 'select /* lab06-parse */%';
