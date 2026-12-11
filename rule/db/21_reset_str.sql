-- 의심거래 실습의 테이블, 뷰, 규칙을 지운다. 다시 만들 때는 17, 18, 19번을 차례로 실행한다.
-- 금융 업무 규정 실습 5편 "분석 의견과 판단 근거 조회하기" 절 끝에서 쓴다. 실습 데이터를 처음부터 다시 만들 때 실행한다.
-- RULEBOOK 계정으로 실행한다.
-- 뷰를 지우면 TELLER에 부여한 조회 권한도 사라지므로, 22번으로 TELLER 계정도 지운다.
DROP VIEW v_teller_tx;
DROP TABLE str_case;
DROP TABLE acct_tx;
DROP TABLE str_rule;
DELETE FROM reg_rule WHERE rule_id IN ('R-STR-01', 'R-STR-02', 'R-STR-03');
COMMIT;
