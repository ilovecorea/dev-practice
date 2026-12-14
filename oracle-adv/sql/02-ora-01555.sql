-- 거래 테이블을 전체 테이블 스캔으로 읽으면서, 앞으로 읽을 거래를 고치고 100건마다 COMMIT 한다.
set serveroutput on feedback off
declare
  n number := 0;
  last_id number;
begin
  for r in (select txn_id, memo from txn) loop
    last_id := r.txn_id;
    update txn set memo = '변경 ' || to_char(systimestamp, 'HH24MISSFF3') where txn_id = r.txn_id + 250000;
    n := n + 1;
    if mod(n, 100) = 0 then commit; end if;
  end loop;
  commit;
  dbms_output.put_line('done rows=' || n);
exception
  when others then
    dbms_output.put_line('fetched rows=' || n || ' last txn_id=' || last_id);
    raise;
end;
/
