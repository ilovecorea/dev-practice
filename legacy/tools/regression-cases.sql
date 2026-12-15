-- 회귀 검증용 계좌마다 잔액 조회 1건과 이자 조회 6건의 입력을 만든다. LEGACY로 접속해 실행한다.
-- 이자 조회의 기준일은 가입일, 가입 다음 날, 만기 전날, 만기일, 만기 다음 날, 2026년 12월 31일이다.
SET DEFINE OFF PAGESIZE 0 FEEDBACK OFF HEADING OFF TRIMSPOOL ON TRIMOUT ON LINESIZE 300
SELECT 'BAL-' || acct_no || CHR(9) || 'txCode=DP1001&acctNo=' || acct_no
FROM acct_mst WHERE acct_no LIKE '19%'
UNION ALL
SELECT 'INT-' || a.acct_no || '-' || d.base_dt || CHR(9)
       || 'txCode=DP3001&acctNo=' || a.acct_no || '&baseDt=' || d.base_dt
FROM acct_mst a
CROSS APPLY (
  SELECT a.open_dt base_dt FROM dual UNION
  SELECT TO_CHAR(TO_DATE(a.open_dt, 'YYYYMMDD') + 1, 'YYYYMMDD') FROM dual UNION
  SELECT TO_CHAR(TO_DATE(NVL(a.mtrt_dt, a.open_dt), 'YYYYMMDD') - 1, 'YYYYMMDD') FROM dual UNION
  SELECT NVL(a.mtrt_dt, a.open_dt) FROM dual UNION
  SELECT TO_CHAR(TO_DATE(NVL(a.mtrt_dt, a.open_dt), 'YYYYMMDD') + 1, 'YYYYMMDD') FROM dual UNION
  SELECT '20261231' FROM dual
) d
WHERE a.acct_no LIKE '19%'
ORDER BY 1;
