-- 창구 직원 계정 TELLER를 만들고, 계좌 거래 뷰만 조회할 수 있게 한다. SYS로 접속해 실행한다.
-- 금융 업무 규정 실습 5편 "창구 직원 계정의 권한 나누기" 절에서 쓴다. 17번으로 v_teller_tx 뷰를 만든 뒤 실행한다.
-- SYS 계정으로 실행한다(컨테이너 안에서 sqlplus -s / as sysdba). 비밀번호는 실습용 값이다.
ALTER SESSION SET CONTAINER = FREEPDB1;

CREATE USER teller IDENTIFIED BY "teller123";
GRANT CREATE SESSION TO teller;
-- str_case에는 권한을 부여하지 않는다. 그래서 TELLER 계정으로는 의심거래 검토 건을 조회할 수 없다
GRANT SELECT ON rulebook.v_teller_tx TO teller;
