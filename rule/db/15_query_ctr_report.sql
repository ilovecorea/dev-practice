-- 기록한 고액현금거래 보고 대상과 보고 기한을 조회한다.
-- 금융 업무 규정 실습 4편 "Java로 보고 대상 기록하기" 절에서 쓴다. CtrBatch를 실행한 뒤 조회한다.
-- RULEBOOK 계정으로 실행한다.
SET LINESIZE 120
COLUMN party_key FORMAT A9
COLUMN direction FORMAT A4
COLUMN status FORMAT A6
SELECT report_id, party_key, TO_CHAR(tx_date, 'YYYY-MM-DD') AS tx_date, direction, total,
       TO_CHAR(due_date, 'YYYY-MM-DD') AS due_date, status
  FROM ctr_report
 ORDER BY report_id;
