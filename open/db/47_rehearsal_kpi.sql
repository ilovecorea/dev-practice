-- 한 회차의 관리 지표(적재율, 오류율, 전환 시간)를 계산한다. TOBE로 접속해 실행한다.
-- 적재율과 오류율은 현재 테이블로 계산하므로, 그 회차의 리허설을 마친 직후에 실행한다.
-- 전환 시간은 이행 전 상태로 되돌리기부터 통계 정보 수집까지(1~5단계)의 시간이다.
DEFINE run = 'RUN10'
SET VERIFY OFF LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN item FORMAT A30
COLUMN val  FORMAT A20
WITH src AS (
  SELECT (SELECT COUNT(*) FROM asis.cust_mst) + (SELECT COUNT(*) FROM asis.acct_mst)
       + (SELECT COUNT(*) FROM asis.trx_hist) cnt FROM dual
),
err AS (
  SELECT (SELECT COUNT(*) FROM err$_customer WHERE ora_err_tag$ = '&run')
       + (SELECT COUNT(*) FROM err$_account WHERE ora_err_tag$ = '&run') cnt FROM dual
),
loaded AS (
  SELECT COUNT(CASE WHEN n > 0 THEN 1 END) done, COUNT(*) total
    FROM (SELECT (SELECT COUNT(*) FROM customer) n FROM dual
          UNION ALL SELECT (SELECT COUNT(*) FROM account) FROM dual
          UNION ALL SELECT (SELECT COUNT(*) FROM account_transaction) FROM dual)
),
tm AS (
  SELECT SUM(EXTRACT(MINUTE FROM (ended_at - started_at)) * 60
           + EXTRACT(SECOND FROM (ended_at - started_at))) sec
    FROM rehearsal_log WHERE run_tag = '&run' AND step_no BETWEEN 1 AND 5
)
SELECT '적재율(적재 완료 테이블/대상)' item, done || '/' || total || ' (' || ROUND(done / total * 100) || '%)' val FROM loaded
UNION ALL SELECT '오류율(오류 행/원천 행)', err.cnt || '/' || src.cnt || ' (' || ROUND(err.cnt / src.cnt * 100, 4) || '%)' FROM err, src
UNION ALL SELECT '전환 시간(1~5단계, 초)', TO_CHAR(sec, 'FM990.0') FROM tm;
