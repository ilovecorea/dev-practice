-- 상속인별 법정상속분, 계좌별 상속분과 지급한 금액, 지급 내역, 계좌 잔액과 거래정지를 조회한다.
-- 금융 업무 규정 실습 7편 "상속분과 지급 내역 조회하기" 절에서 쓴다. InheritanceDemo를 실행한 뒤 조회한다.
-- RULEBOOK 계정으로 실행한다.
SET LINESIZE 200
SET PAGESIZE 100
COLUMN heir_key FORMAT A8
COLUMN relation FORMAT A10
COLUMN acct_no FORMAT A15
COLUMN method FORMAT A12
COLUMN doc FORMAT A60
COLUMN owner_key FORMAT A9
COLUMN heir FORMAT A8
COLUMN share_ratio FORMAT A11

-- 상속인별 법정상속분
SELECT h.heir_key, h.relation, h.renounced, h.share_num || '/' || h.share_den AS share_ratio
  FROM inherit_heir h JOIN inherit_case c ON c.case_id = h.case_id
 WHERE c.owner_key = 'P302'
 ORDER BY h.heir_key;

-- 입출금 계좌의 상속인별 법정상속분과 지급한 금액
SELECT s.acct_no, s.heir_key, s.renounced, s.share_amt, s.paid, s.share_amt - s.paid AS remaining
  FROM v_heir_share s JOIN inherit_case c ON c.case_id = s.case_id
 WHERE c.owner_key = 'P302' AND s.acct_no = '110-003-000002'
 ORDER BY s.acct_no, s.heir_key;

-- 상속 지급 내역
SELECT p.acct_no, NVL(p.heir_key, '(전원)') AS heir, p.method, p.amount, p.doc
  FROM inherit_payment p
 ORDER BY p.pay_id;

-- 계좌 잔액과 사망 거래정지
SELECT a.acct_no, a.owner_key, a.balance,
       (SELECT COUNT(*) FROM acct_restriction r
         WHERE r.acct_no = a.acct_no AND r.type_code = 'DEATH' AND r.status = '유효') AS death_stop
  FROM dep_account a
 WHERE a.owner_key IN ('P301', 'P302')
 ORDER BY a.acct_no;
