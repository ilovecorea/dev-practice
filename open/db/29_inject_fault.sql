-- 검증 SQL이 잘못된 이행을 잡아내는지 시험하려고, 새 시스템 데이터에 일부러 오류 세 가지를 넣는다. TOBE로 접속해 실행한다.
-- 시험이 끝나면 db/30_restore_fault.sql 로 되돌린다.
-- 오류 1: 잔액 변환 오류
UPDATE account SET balance = balance + 1000 WHERE account_no = '110000007857';
-- 오류 2: 거래 한 건 적재 누락
DELETE FROM account_transaction WHERE account_no = '110000010808' AND seq = 5;
-- 오류 3: 이름 변환 오류
UPDATE customer SET customer_name = '장은테' WHERE customer_id = 51904;
COMMIT;
