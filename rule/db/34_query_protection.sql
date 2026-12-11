-- 고객별 보호 금액, 보호 대상이 아닌 계좌, 휴면예금의 통지와 출연 기록을 조회한다.
-- 금융 업무 규정 실습 8편 "보호 금액 조회하기" 절과 "출연 뒤 보호 금액 조회하기" 절에서 쓴다. DormantDemo를 실행하기 전과 뒤에 한 번씩 조회한다.
-- RULEBOOK 계정으로 실행한다.
SET LINESIZE 200
SET PAGESIZE 100
COLUMN cust_key FORMAT A8
COLUMN limit_group FORMAT A12
COLUMN acct_no FORMAT A15
COLUMN product_code FORMAT A8
COLUMN status FORMAT A6
COLUMN notified_on FORMAT A11
COLUMN contributed_on FORMAT A14

-- 고객별, 한도 적용 구분별 보호 금액
SELECT cust_key, limit_group, deposit_sum, debt_sum, protected_amt
  FROM v_protection
 ORDER BY cust_key, limit_group;

-- 보호 대상이 아닌 계좌
SELECT a.cust_key, a.acct_no, a.product_code, a.principal
  FROM prot_account a JOIN protect_product p ON p.product_code = a.product_code
 WHERE p.protected = 'N';

-- 고객 Q403 계좌의 상태와 통지, 출연 기록
SELECT a.acct_no, a.status, a.principal + a.interest AS amount, TO_CHAR(n.notified_on, 'YYYY-MM-DD') AS notified_on,
       TO_CHAR(c.contributed_on, 'YYYY-MM-DD') AS contributed_on
  FROM prot_account a
  LEFT JOIN dormant_notice n ON n.acct_no = a.acct_no
  LEFT JOIN dormant_contribution c ON c.acct_no = a.acct_no
 WHERE a.cust_key = 'Q403'
 ORDER BY a.acct_no;
