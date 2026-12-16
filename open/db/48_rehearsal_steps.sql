-- 한 회차의 단계별 시작과 끝 시각을 출력한다. 끝 시각이 빈 단계에서 멈춘 것이다. TOBE로 접속해 실행한다.
DEFINE run = 'RUN10'
SET VERIFY OFF LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN step_name FORMAT A24
COLUMN started   FORMAT A8
COLUMN ended     FORMAT A8
SELECT step_no, step_name, TO_CHAR(started_at, 'HH24:MI:SS') started, TO_CHAR(ended_at, 'HH24:MI:SS') ended
  FROM rehearsal_log WHERE run_tag = '&run' ORDER BY step_no;
