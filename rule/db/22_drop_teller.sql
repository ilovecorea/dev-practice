-- 창구 직원 계정 TELLER를 지운다. SYS로 접속해 실행한다.
-- 금융 업무 규정 실습 5편 "분석 의견과 판단 근거 조회하기" 절 끝에서 쓴다. 21번 다음에 실행한다.
ALTER SESSION SET CONTAINER = FREEPDB1;
DROP USER teller CASCADE;
