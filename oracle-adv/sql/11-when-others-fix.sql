-- 오류를 기록한 뒤 다시 발생시키게 고쳐, 호출이 실패로 끝나고 출금도 되돌려지는지 본다.
set serveroutput on
set linesize 200
begin
  acct_pkg.transfer('110-000001', '999-999999', 50000);
exception
  when others then
    dbms_output.put_line('error: ' || sqlerrm);
    dbms_output.put_line('backtrace: ' || dbms_utility.format_error_backtrace);
    raise;
end;
/
select acct_pkg.balance_of('110-000001') after_balance from dual;
