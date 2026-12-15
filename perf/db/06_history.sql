-- 5편: 거래 내역 조회 실습용으로 transfer_log에 이체 내역 200만 건을 넣는다. PERF로 접속해 실행한다.
-- 계좌 10만 개마다 평균 20건이 되도록 출금 계좌를 고르게 나눈다. 계좌 번호 인덱스는 만들지 않는다.
INSERT /*+ APPEND */ INTO transfer_log (from_account, to_account, amount, created_at)
SELECT 'A' || LPAD(MOD(LEVEL - 1, 100000) + 1, 9, '0'),
       'A' || LPAD(MOD(LEVEL * 7, 100000) + 1, 9, '0'),
       1000,
       TIMESTAMP '2026-11-01 00:00:00' + NUMTODSINTERVAL(LEVEL, 'SECOND')
FROM dual CONNECT BY LEVEL <= 2000000;
COMMIT;
EXEC DBMS_STATS.GATHER_TABLE_STATS(USER, 'TRANSFER_LOG');
SELECT (SELECT COUNT(*) FROM transfer_log) AS cnt,
       ROUND(bytes / 1024 / 1024) AS mb
FROM user_segments WHERE segment_name = 'TRANSFER_LOG';
