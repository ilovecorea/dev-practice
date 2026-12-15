-- 7편: 거래 내역 조회 SQL의 실행 계획과 실제 처리 건수를 인덱스가 있을 때와 없을 때 비교한다. PERF로 접속해 실행한다.
-- 인덱스는 지우지 않고 INVISIBLE로 옵티마이저에게만 숨긴다. 마지막에 다시 VISIBLE로 되돌린다.
SET LINESIZE 200 PAGESIZE 100 FEEDBACK OFF
-- 조회 결과 20건은 화면에 출력되고, 그 아래에 실행 계획이 출력된다.
VARIABLE acc VARCHAR2(20)
EXEC :acc := 'A000000001'

PROMPT == index invisible
ALTER INDEX transfer_log_from_ix INVISIBLE;
SELECT /*+ GATHER_PLAN_STATISTICS */ transfer_id, from_account, to_account, amount, created_at FROM transfer_log
WHERE from_account = :acc ORDER BY transfer_id DESC FETCH FIRST 20 ROWS ONLY;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY_CURSOR(NULL, NULL, 'ALLSTATS LAST'));

PROMPT == index visible
ALTER INDEX transfer_log_from_ix VISIBLE;
SELECT /*+ GATHER_PLAN_STATISTICS */ transfer_id, from_account, to_account, amount, created_at FROM transfer_log
WHERE from_account = :acc ORDER BY transfer_id DESC FETCH FIRST 20 ROWS ONLY;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY_CURSOR(NULL, NULL, 'ALLSTATS LAST'));
