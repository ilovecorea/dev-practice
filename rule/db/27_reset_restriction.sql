-- 6편 실습 테이블과 뷰를 지운다. 트리거는 테이블과 함께 지워진다
-- 금융 업무 규정 실습 6편 "제한과 지급 가능 금액 조회하기" 절 끝에서 쓴다. 처음부터 다시 실습할 때 실행하고, 24번과 25번을 다시 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 7편의 실습 테이블이 dep_account를 참조하므로, 7편 테이블이 있으면 31번을 먼저 실행한다.
DROP VIEW v_payable;
DROP TABLE acct_restriction;
DROP TABLE dep_account;
DROP TABLE restriction_type;
