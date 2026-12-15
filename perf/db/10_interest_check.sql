-- 8편: 배치 결과를 확인한다. 이자 내역 건수와 합계, 결산을 마친 계좌 수, 잔액에 더한 이자와 이자 내역의 합계가 같은지 본다.
-- 기댓값은 원래 잔액(10_interest_reset.sql과 같은 식)으로 SQL이 직접 계산한 이자 합계다. PERF로 접속해 실행한다.
SET LINESIZE 200 FEEDBACK OFF
COLUMN expected FORMAT 999,999,999,999
COLUMN logged FORMAT 999,999,999,999
COLUMN added FORMAT 999,999,999,999
SELECT (SELECT COUNT(*) FROM interest_log) AS logs,
       (SELECT COUNT(*) FROM deposit WHERE last_interest_date = DATE '2026-12-31') AS done,
       (SELECT SUM(FLOOR((MOD(TO_NUMBER(SUBSTR(account_no, 2)) * 7919, 10000000) + 10000) * rate * 91 / 365))
          FROM deposit) AS expected,
       (SELECT SUM(interest) FROM interest_log) AS logged,
       (SELECT SUM(balance - (MOD(TO_NUMBER(SUBSTR(account_no, 2)) * 7919, 10000000) + 10000)) FROM deposit) AS added
FROM dual;
