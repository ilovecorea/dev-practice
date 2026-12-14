-- 세션 B: 같은 계좌에 1만 원을 더한다. 세션 A가 COMMIT 할 때까지 기다린다.
set timing on
update account set balance = balance + 10000 where account_no = '110-000001';
commit;
