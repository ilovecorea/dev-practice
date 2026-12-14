-- 세션 A가 뺀 100만 원을 되돌린다.
update account set balance = balance + 1000000 where account_no = '110-000001';
commit;
