-- 테스트를 다시 하기 전에 계좌 잔액과 이체 내역을 처음 상태로 되돌린다. PERF로 접속해 실행한다.
set timing on
COLUMN total FORMAT 999,999,999,999
UPDATE account SET balance = 1000000, updated_at = SYSTIMESTAMP;
COMMIT;
TRUNCATE TABLE transfer_log;

-- 확인: 계좌 수, 잔액 합계, 이체 내역 건수
SELECT (SELECT COUNT(*) FROM account) AS accounts,
       (SELECT SUM(balance) FROM account) AS total,
       (SELECT COUNT(*) FROM transfer_log) AS transfers
FROM dual;
