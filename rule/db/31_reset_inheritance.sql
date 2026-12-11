-- 7편 실습 테이블과 뷰, 데이터를 지운다. 6편 테이블은 남긴다
-- 금융 업무 규정 실습 7편 "상속분과 지급 내역 조회하기" 절 끝에서 쓴다. 처음부터 다시 실습할 때 실행하고, 28번부터 다시 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 7편에서 더한 계좌(110-003-), 거래정지, 제한 종류(DEATH)만 6편 테이블에서 지운다.
DROP VIEW v_heir_share;
DROP VIEW v_inherit_payable;
DROP TABLE inherit_payment;
DROP TABLE bank_policy;
DROP TABLE inherit_heir;
DROP TABLE inherit_case_acct;
DROP TABLE inherit_case;
DELETE FROM acct_restriction WHERE acct_no LIKE '110-003-%';
DELETE FROM dep_account WHERE acct_no LIKE '110-003-%';
DELETE FROM restriction_type WHERE type_code = 'DEATH';
COMMIT;
