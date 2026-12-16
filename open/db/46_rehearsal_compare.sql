-- 거래 내역 이행 방식별로 단계 소요 시간의 중앙값을 비교한다. TOBE로 접속해 실행한다.
-- RUN3~RUN5 는 SQL 한 문장(13_trx_sql.sql), RUN6~RUN8 은 APPEND와 제약 조건 끔(18_trx_append_noidx.sql)이다.
SET LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN step_no   FORMAT 99
COLUMN step_name FORMAT A24
COLUMN sql_med   FORMAT 9,990.0
COLUMN app_med   FORMAT 9,990.0
WITH t AS (
  SELECT run_tag, step_no, step_name,
         EXTRACT(MINUTE FROM (ended_at - started_at)) * 60
       + EXTRACT(SECOND FROM (ended_at - started_at)) sec
    FROM rehearsal_log
   WHERE run_tag IN ('RUN3', 'RUN4', 'RUN5', 'RUN6', 'RUN7', 'RUN8')
)
SELECT step_no, step_name,
       MEDIAN(CASE WHEN run_tag IN ('RUN3', 'RUN4', 'RUN5') THEN sec END) sql_med,
       MEDIAN(CASE WHEN run_tag IN ('RUN6', 'RUN7', 'RUN8') THEN sec END) app_med
  FROM t
 GROUP BY step_no, step_name
 ORDER BY step_no;
