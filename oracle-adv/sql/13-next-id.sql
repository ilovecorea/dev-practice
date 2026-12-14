-- 이행한 대상 스키마에 거래 한 건을 넣어, ID 열이 어떤 번호를 붙이는지 본다. 끝에서 롤백한다. sysdba로 실행한다.
alter session set container = FREEPDB1;
set serveroutput on
declare
  v_id number;
begin
  insert into bank_new.txn (account_no, txn_type, amount, balance_after, txn_at, memo)
  values ('110-000001', 'DEPOSIT', 1000, 0, systimestamp, 'next id check')
  returning txn_id into v_id;
  dbms_output.put_line('new txn_id: ' || v_id);
  rollback;
end;
/
