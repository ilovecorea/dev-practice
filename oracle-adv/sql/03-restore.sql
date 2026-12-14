-- 계좌 110-000001의 잔액을 실습 전 값인 2,680,000원으로 되돌린다.
update account set balance = 2680000 where account_no = '110-000001';
commit;
