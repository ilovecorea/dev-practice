-- 한 회차의 단계 소요 시간과 누적 시간을 출력한다. TOBE로 접속해 실행한다.
-- 다른 회차를 보려면 DEFINE run 의 값을 바꾼다.
DEFINE run = 'RUN3'
SET VERIFY OFF
SET LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN run_tag   FORMAT A6
COLUMN step_no   FORMAT 99
COLUMN step_name FORMAT A24
COLUMN sec       FORMAT 9,990.0
COLUMN cum_sec   FORMAT 9,990.0
SELECT run_tag, step_no, step_name, sec,
       SUM(sec) OVER (PARTITION BY run_tag ORDER BY step_no) cum_sec
  FROM (SELECT run_tag, step_no, step_name,
               EXTRACT(MINUTE FROM (ended_at - started_at)) * 60
             + EXTRACT(SECOND FROM (ended_at - started_at)) sec
          FROM rehearsal_log
         WHERE run_tag = '&run')
 ORDER BY run_tag, step_no;
