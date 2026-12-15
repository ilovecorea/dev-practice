-- 실습 데이터를 1편 직후 상태로 되돌린다. 테이블 구조는 그대로 둔다.
DELETE FROM tx_guid;
DELETE FROM tx_log;
DELETE FROM tx_history;
DELETE FROM account WHERE account_no NOT LIKE '100-01-%' AND account_no NOT LIKE '900-01-%';
UPDATE account SET balance = 500000, updated_at = SYSDATE WHERE account_no = '100-01-000001';
UPDATE account SET balance = 1200000, updated_at = SYSDATE WHERE account_no = '100-01-000002';
-- 11편부터: 배치용 계좌의 잔액을 처음 값(일련번호 × 10)으로 되돌린다. 계좌가 없으면 0건이다.
UPDATE account SET balance = TO_NUMBER(SUBSTR(account_no, 8)) * 10 WHERE account_no LIKE '900-01-%' AND balance <> TO_NUMBER(SUBSTR(account_no, 8)) * 10;
-- 10편부터: 영업일을 처음 값으로 되돌린다. 테이블이 없으면 이 줄은 오류가 나도 된다.
UPDATE sys_control SET ctl_value = '20261215', updated_at = SYSDATE WHERE ctl_key = 'BIZ_DATE';
COMMIT;
