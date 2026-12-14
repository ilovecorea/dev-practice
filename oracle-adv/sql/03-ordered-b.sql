-- 세션 B: 계좌 2에서 계좌 1로 이체한다. 잠그는 순서는 세션 A와 같이 계좌 번호가 작은 계좌부터다.
set timing on
select balance from account where account_no = '110-000001' for update;
select balance from account where account_no = '110-000002' for update;
update account set balance = balance - 10000 where account_no = '110-000002';
update account set balance = balance + 10000 where account_no = '110-000001';
commit;
