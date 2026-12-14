-- 세션 B: 같은 계좌를 NOWAIT, WAIT 3, SKIP LOCKED 로 차례로 잠가 본다.
set timing on
select account_no, balance from account where account_no = '110-000001' for update nowait;
select account_no, balance from account where account_no = '110-000001' for update wait 3;
select account_no, balance from account where account_no in ('110-000001', '110-000002') for update skip locked;
rollback;
