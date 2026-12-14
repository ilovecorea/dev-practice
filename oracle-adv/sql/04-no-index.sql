-- 인덱스 열을 가공하거나 데이터 타입이 다른 값과 비교하는 조건 네 가지의 실행 계획을 본다.
set linesize 200 pagesize 100 feedback off
-- 1) 문자형 열을 숫자와 비교했다
explain plan for select txn_id from txn where account_no = 110000001;
select * from table(dbms_xplan.display(format => 'BASIC +PREDICATE'));
-- 2) 앞에 와일드카드가 있는 LIKE
explain plan for select txn_id from txn where account_no like '%000001';
select * from table(dbms_xplan.display(format => 'BASIC +PREDICATE'));
-- 3) 열의 일부를 잘라 비교했다
explain plan for select txn_id from txn where substr(account_no, 5) = '000001';
select * from table(dbms_xplan.display(format => 'BASIC +PREDICATE'));
-- 4) 부정(<>) 조건
explain plan for select txn_id from txn where account_no <> '110-000001';
select * from table(dbms_xplan.display(format => 'BASIC +PREDICATE'));
