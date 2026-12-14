-- 이번 실습에서 바꾼 잔액과 남긴 거래 내역을 되돌리고, 이체 패키지를 지운다.
update account set balance = 2680000 where balance <> 2680000;
delete from txn where txn_id > 500000;
commit;
drop package acct_pkg;
select count(*) changed_accounts from account where balance <> 2680000;
select count(*) objects from user_objects where object_type like 'PACKAGE%' or object_type = 'FUNCTION';
