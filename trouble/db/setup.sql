-- 8편 실습 스키마. bank 사용자로 한 번 실행한다.
-- docker exec -i trouble-oracle sqlplus -s bank/bank@FREEPDB1 < db/setup.sql
SET ECHO ON TIMING ON
CREATE TABLE IF NOT EXISTS account (
    account_no VARCHAR2(20) PRIMARY KEY,
    balance    NUMBER(15) NOT NULL
);
CREATE TABLE IF NOT EXISTS tx_history (
    tx_id      NUMBER(12) PRIMARY KEY,
    account_no VARCHAR2(20) NOT NULL,
    tx_date    DATE NOT NULL,
    amount     NUMBER(15) NOT NULL,
    memo       VARCHAR2(100)
);
TRUNCATE TABLE account;
TRUNCATE TABLE tx_history;
INSERT INTO account
SELECT '110-' || LEVEL, 1000000 FROM dual CONNECT BY LEVEL <= 100;
-- 거래 내역 400만 건. 2026년 1월 1일부터 365일에 고르게 나눈다.
INSERT /*+ APPEND */ INTO tx_history
SELECT (a.n - 1) * 2000 + b.n,
       '110-' || MOD((a.n - 1) * 2000 + b.n, 100),
       DATE '2026-01-01' + MOD((a.n - 1) * 2000 + b.n, 365) + MOD(b.n, 86400) / 86400,
       MOD(b.n * 37, 100000),
       RPAD('거래 메모', 80, '*')
FROM (SELECT LEVEL n FROM dual CONNECT BY LEVEL <= 2000) a,
     (SELECT LEVEL n FROM dual CONNECT BY LEVEL <= 2000) b;
COMMIT;
CREATE INDEX IF NOT EXISTS ix_tx_history_date ON tx_history (tx_date);
EXEC DBMS_STATS.GATHER_TABLE_STATS(USER, 'TX_HISTORY')
EXEC DBMS_STATS.GATHER_TABLE_STATS(USER, 'ACCOUNT')
SELECT COUNT(*) FROM tx_history;
EXIT
