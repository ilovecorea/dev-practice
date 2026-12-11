-- 고객의 실명번호 저장 값과 계좌별 실명확인 근거를 조회한다.
-- 금융 업무 규정 실습 2편 "Java로 실명확인 기록과 함께 계좌 개설하기" 절에서 쓴다. RealNameDemo를 실행한 뒤 조회한다.
-- RULEBOOK 계정으로 실행한다.
SET LINESIZE 120
COLUMN rn_type FORMAT A12
COLUMN checker_id FORMAT A10
COLUMN explained FORMAT A9
COLUMN cust_no FORMAT A7
COLUMN rn_masked FORMAT A15
COLUMN enc_head FORMAT A16
-- 고객별 실명번호 저장 값. 암호문은 길이(바이트)와 앞 16자리(16진수)만 보여 준다
SELECT cust_no, rn_type, rn_masked, UTL_RAW.LENGTH(rn_enc) AS enc_len,
       SUBSTR(RAWTOHEX(rn_enc), 1, 16) AS enc_head
  FROM customer;
COLUMN acct_no FORMAT A14
COLUMN id_doc FORMAT A10
COLUMN article FORMAT A30
COLUMN checked FORMAT A16
-- 계좌마다 개설 근거가 된 실명확인 기록과 그 증표의 근거 조문을 함께 보여 준다
SELECT a.acct_no, c.id_doc, TO_CHAR(c.checked_at, 'YYYY-MM-DD HH24:MI') AS checked,
       c.checker_id, c.explained, r.article
  FROM account a
  JOIN rn_check c ON c.check_id = a.rn_check_id
  JOIN rn_doc_rule r ON r.cust_type = c.cust_type AND r.rn_type = c.rn_type AND r.id_doc = c.id_doc;
