-- 느린 SQL(인덱스 없는 계좌 번호 조회)과 빠른 SQL(기본 키 조회)을 함께 실행해 부하를 만든다.
set timing on
declare
  v_sum number;
begin
  for i in 1 .. 15000 loop
    execute immediate
      'select /* slow-sql */ sum(amount) from txn where account_no = :1'
      into v_sum using '110-' || lpad(mod(i, 1000) + 1, 6, '0');
  end loop;
  for i in 1 .. 30000 loop
    execute immediate
      'select /* fast-sql */ amount from txn where txn_id = :1'
      into v_sum using mod(i, 500000) + 1;
  end loop;
end;
/
