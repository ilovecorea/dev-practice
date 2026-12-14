-- 없는 계좌로 이체하는 호출을 WHEN OTHERS THEN NULL로 감싸, 오류가 사라지고 출금만 남는지 본다.
set serveroutput on
select acct_pkg.balance_of('110-000001') before_balance from dual;
begin
  acct_pkg.transfer('110-000001', '999-999999', 50000);
exception
  when others then null;
end;
/
select acct_pkg.balance_of('110-000001') after_balance from dual;
rollback;
