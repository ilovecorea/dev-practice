-- 계좌에 건 제한과 해제 근거, 계좌별 지급 가능 금액을 조회한다.
-- 금융 업무 규정 실습 6편 "제한과 지급 가능 금액 조회하기" 절에서 쓴다. RestrictionDemo를 실행한 뒤 조회한다.
-- RULEBOOK 계정으로 실행한다.
SET LINESIZE 200
COLUMN acct_no FORMAT A14
COLUMN type_code FORMAT A11
COLUMN status FORMAT A4
COLUMN ref_no FORMAT A26
COLUMN release_doc FORMAT A40
COLUMN amount FORMAT 999,999,999
-- 계좌에 건 제한과 해제 근거 문서. 트리거에서 거절된 등록도 번호를 하나씩 쓰므로 restr_id에 빈 번호가 생긴다
SELECT r.restr_id, r.acct_no, r.type_code, r.amount, r.ref_no, r.status, r.release_doc
  FROM acct_restriction r
 ORDER BY r.restr_id;

-- 제한 종류별 해제 근거
COLUMN type_name FORMAT A26
COLUMN release_basis FORMAT A80
COLUMN releaser FORMAT A22
SELECT type_code, type_name, release_basis, releaser
  FROM restriction_type
 ORDER BY type_code;

-- 계좌별 잔액, 금액 제한의 합계, 계좌 전부 제한 여부, 지급 가능 금액
COLUMN product FORMAT A6
COLUMN balance FORMAT 999,999,999
COLUMN restricted_amt FORMAT 999,999,999
COLUMN payable FORMAT 999,999,999
COLUMN whole_stop FORMAT A10
SELECT acct_no, product, balance, restricted_amt, whole_stop, payable
  FROM v_payable
 ORDER BY acct_no;
