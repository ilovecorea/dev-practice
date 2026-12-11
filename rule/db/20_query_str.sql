-- 의심거래 검토 건의 분석 의견과 판단 근거, 판단이 끝나지 않은 건의 경과 일수를 조회한다.
-- 금융 업무 규정 실습 5편 "분석 의견과 판단 근거 조회하기" 절에서 쓴다. StrDemo를 실행한 뒤 조회한다.
-- RULEBOOK 계정으로 실행한다.
SET LINESIZE 160
COLUMN party_key FORMAT A9
COLUMN rule_code FORMAT A8
COLUMN status FORMAT A4
COLUMN writer FORMAT A6
COLUMN reviewer FORMAT A8
COLUMN analysis FORMAT A80
COLUMN reason FORMAT A90

-- 분석 담당자(작성자)의 분석 의견
SELECT case_id, party_key, rule_code, status, writer, analysis
  FROM str_case
 ORDER BY case_id;

-- 보고책임자(판단자)의 판단 근거
SELECT case_id, status, reviewer, reason
  FROM str_case
 WHERE status IN ('보고', '종결')
 ORDER BY case_id;

-- 판단이 끝나지 않은 건. 법 제4조제1항의 "지체 없이"를 지키려면 이 목록이 쌓이지 않아야 한다.
-- days_open은 실행한 날짜(SYSDATE)에서 탐지 기준일을 뺀 일수다
COLUMN detected_on FORMAT A11
SELECT case_id, party_key, rule_code, status, TO_CHAR(detected_on, 'YYYY-MM-DD') AS detected_on,
       TRUNC(SYSDATE) - detected_on AS days_open
  FROM str_case
 WHERE status IN ('탐지', '분석')
 ORDER BY detected_on, case_id;
