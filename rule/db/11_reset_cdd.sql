-- 고객확인 실습(CddDemo)에서 만든 고객, 계좌, 고객확인 기록을 지운다. 기준 데이터는 남긴다.
-- 금융 업무 규정 실습 3편 "자주 발생하는 오류" 절에서 쓴다. CddDemo를 다시 실행하기 전에 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 2편에서 만든 고객과 계좌는 지우지 않는다. 외래 키로 참조하는 쪽부터 지운다.
DELETE FROM account WHERE cust_no IN ('C0011', 'C0012', 'C0013');
DELETE FROM cdd_item_value WHERE cdd_id IN (SELECT cdd_id FROM cdd_record WHERE cust_no IN ('C0011', 'C0012', 'C0013'));
DELETE FROM cdd_record WHERE cust_no IN ('C0011', 'C0012', 'C0013');
DELETE FROM rn_check WHERE cust_no IN ('C0011', 'C0012', 'C0013');
DELETE FROM customer WHERE cust_no IN ('C0011', 'C0012', 'C0013');
COMMIT;
