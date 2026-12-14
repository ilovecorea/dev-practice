-- 패키지로 10만 원을 이체하고 두 계좌의 잔액을 본다. 이어서 잔액보다 큰 금액과 없는 계좌로 이체해 오류와, 실패한 호출 뒤의 잔액을 본다. 끝에서 롤백해 잔액을 되돌린다.
set serveroutput on
exec acct_pkg.transfer('110-000001', '110-000002', 100000)
select acct_pkg.balance_of('110-000001') from_balance, acct_pkg.balance_of('110-000002') to_balance from dual;
exec acct_pkg.transfer('110-000001', '110-000002', 99999999)
exec acct_pkg.transfer('110-000001', '999-999999', 1000)
select acct_pkg.balance_of('110-000001') from_balance from dual;
rollback;
select acct_pkg.balance_of('110-000001') from_balance, acct_pkg.balance_of('110-000002') to_balance from dual;
