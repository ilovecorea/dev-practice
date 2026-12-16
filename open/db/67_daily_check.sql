-- 운영 담당자의 일일 점검: 마지막 마감일의 대사 결과와 대사 배치의 최근 실행 결과를 출력한다. TOBE로 접속해 실행한다.
SET LINESIZE 140 PAGESIZE 100 TAB OFF
COLUMN base_date  FORMAT A10 HEADING '마감일'
COLUMN check_item FORMAT A16 HEADING '대사 항목'
COLUMN val1       FORMAT 999,999,999,990 HEADING '기준 값'
COLUMN val2       FORMAT 999,999,999,990 HEADING '비교 값'
COLUMN result     FORMAT A6  HEADING '결과'
PROMPT [1] 마지막 마감일의 일 마감 대사 결과
SELECT TO_CHAR(base_date, 'YYYY-MM-DD') base_date, check_item, val1, val2, result
  FROM recon_result
 WHERE base_date = (SELECT MAX(base_date) FROM recon_result)
 ORDER BY check_no;

COLUMN job_name    FORMAT A16 HEADING '배치 작업'
COLUMN started     FORMAT A19 HEADING '시작 시각'
COLUMN status      FORMAT A10 HEADING '결과'
COLUMN next_run    FORMAT A19 HEADING '다음 실행'
PROMPT [2] 대사 배치의 최근 실행 결과와 다음 실행 시각
SELECT d.job_name, TO_CHAR(d.actual_start_date AT TIME ZONE 'Asia/Seoul', 'YYYY-MM-DD HH24:MI:SS') started, d.status,
       TO_CHAR(j.next_run_date AT TIME ZONE 'Asia/Seoul', 'YYYY-MM-DD HH24:MI:SS') next_run
  FROM user_scheduler_job_run_details d
  JOIN user_scheduler_jobs j ON j.job_name = d.job_name
 WHERE d.log_id = (SELECT MAX(log_id) FROM user_scheduler_job_run_details WHERE job_name = d.job_name);
