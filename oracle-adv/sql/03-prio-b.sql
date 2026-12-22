-- 26ai 전용. 세션 B(높은 우선순위): 같은 계좌를 바꾼다.
set timing on feedback on
alter session set txn_priority = HIGH;
update account set balance = balance + 10000 where account_no = '110-000001';
rollback;
