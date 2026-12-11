-- 고액현금거래 실습의 테이블과 규칙을 지운다. 다시 만들 때는 12, 13번을 차례로 실행한다.
-- 금융 업무 규정 실습 4편 실습을 처음부터 다시 할 때 쓴다.
-- RULEBOOK 계정으로 실행한다.
-- cash_tx와 aml_policy는 5편의 STR-R03 탐지에서도 읽으므로, 5편을 실습하는 동안에는 지우지 않는다.
DROP TABLE ctr_report;
DROP TABLE cash_tx;
DROP TABLE ctr_exclude_rule;
DROP TABLE aml_policy;
DELETE FROM reg_rule WHERE rule_id = 'R-CTR-04';
DELETE FROM reg_doc WHERE doc_id = 'FTR_SUP';
COMMIT;
