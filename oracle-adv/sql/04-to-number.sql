-- 문자형 열인 계좌 번호를 숫자와 비교하면 Oracle이 열을 숫자로 바꾸다가 오류가 난다.
select count(*) from txn where account_no = 110000001;
