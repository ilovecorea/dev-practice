-- 세션 B: 거래가 하나도 없는 계좌 190-000001을 지운다.
set timing on
delete from account where account_no = '190-000001';
rollback;
