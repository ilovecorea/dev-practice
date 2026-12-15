-- 8편: 배치를 다시 실행하기 전에 잔액과 결산일을 처음 상태로 되돌리고 이자 내역을 비운다. PERF로 접속해 실행한다.
UPDATE deposit SET balance = MOD(TO_NUMBER(SUBSTR(account_no, 2)) * 7919, 10000000) + 10000,
                   last_interest_date = DATE '2026-09-30';
COMMIT;
TRUNCATE TABLE interest_log;
SELECT COUNT(*) AS accounts, SUM(balance) AS total,
       (SELECT COUNT(*) FROM interest_log) AS logs FROM deposit;
