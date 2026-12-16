-- ASIS 스키마의 건수, 금액 합계, 크기를 확인한다. ASIS로 접속해 실행한다.
SET LINESIZE 100 PAGESIZE 100 TAB OFF
COLUMN tbl FORMAT A10
COLUMN prd FORMAT A10
COLUMN st  FORMAT A10
COLUMN rows_cnt FORMAT 9,999,999
COLUMN accts FORMAT 999,999
COLUMN bal_sum FORMAT 999,999,999,999,999

SELECT 'CUST_MST' tbl, COUNT(*) rows_cnt FROM cust_mst
UNION ALL SELECT 'ACCT_MST', COUNT(*) FROM acct_mst
UNION ALL SELECT 'TRX_HIST', COUNT(*) FROM trx_hist;

SELECT p.cd_nm prd, s.cd_nm st, COUNT(*) accts, SUM(a.bal) bal_sum
  FROM acct_mst a
  JOIN cmm_cd p ON p.cd_grp = 'PRD_CD'  AND p.cd = a.prd_cd
  JOIN cmm_cd s ON s.cd_grp = 'ACCT_ST' AND s.cd = a.acct_st
 GROUP BY ROLLUP (p.cd_nm, s.cd_nm)
 ORDER BY p.cd_nm, s.cd_nm;

COLUMN segment_name FORMAT A12
COLUMN mb FORMAT 9,999
SELECT segment_name, ROUND(SUM(bytes) / 1024 / 1024) mb
  FROM user_segments
 WHERE segment_type = 'TABLE'
 GROUP BY segment_name
 ORDER BY segment_name;
