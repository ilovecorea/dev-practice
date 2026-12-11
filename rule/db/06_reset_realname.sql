-- 실명확인 실습 데이터를 지운다. 규칙 데이터(rn_name_rule, rn_doc_rule)는 남긴다.
-- 금융 업무 규정 실습 2편 "자주 발생하는 오류" 절에서 쓴다. RealNameDemo를 다시 실행하기 전에 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 외래 키로 참조하는 쪽부터 account, rn_check, customer 순서로 지운다.
DELETE FROM account;
DELETE FROM rn_check;
DELETE FROM customer;
COMMIT;
