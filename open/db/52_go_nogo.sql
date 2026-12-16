-- 진행 판단 기준(Go/No-Go)을 판정해 GO_NOGO_RESULT 에 기록하고, 오픈 여부를 출력한다. TOBE로 접속해 실행한다.
-- run 은 본 이행의 회차 이름, target 은 이행과 검증(리허설 1~10단계)의 목표 시간(초)이다.
DEFINE run = 'OPEN'
DEFINE target = 60
SET VERIFY OFF FEEDBACK OFF LINESIZE 140 PAGESIZE 100 TAB OFF
DELETE FROM go_nogo_result WHERE run_tag = '&run';

-- G1: 이행 검증 28개 항목이 모두 실행되었다.
INSERT INTO go_nogo_result (run_tag, crit_id, criterion, actual, expected, result)
SELECT '&run', 'G1', '이행 검증 항목 실행 수', COUNT(*), '28',
       CASE WHEN COUNT(*) = 28 THEN 'PASS' ELSE 'FAIL' END
  FROM verify_result WHERE run_tag = '&run';

-- G2: 이행 검증에 FAIL이 없다.
INSERT INTO go_nogo_result (run_tag, crit_id, criterion, actual, expected, result)
SELECT '&run', 'G2', '이행 검증 FAIL 항목 수', COUNT(*), '0',
       CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM verify_result WHERE run_tag = '&run' AND result = 'FAIL';

-- G3: 결산이자 차이 가운데 6편에서 판정한 원인(이율 적용, 원 미만 처리)으로 설명되지 않는 계좌가 없다.
INSERT INTO go_nogo_result (run_tag, crit_id, criterion, actual, expected, result)
SELECT '&run', 'G3', '판정 결과로 설명되지 않는 결산이자 차이', COUNT(*), '0',
       CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM asis.int_stl a
  JOIN interest_settlement t ON t.account_no = a.acct_no AND t.base_date = DATE '2026-06-21'
 WHERE a.base_dt = '20260621' AND a.int_amt <> t.interest
   AND (a.jeoksu <> t.jeoksu
        OR (ROUND(t.jeoksu * a.int_rt / 36500) = ROUND(t.interest_exact)
            AND ROUND(t.interest_exact) = TRUNC(t.interest_exact)));

-- G4: 동결한 뒤 이전 시스템의 데이터가 바뀌지 않았다.
INSERT INTO go_nogo_result (run_tag, crit_id, criterion, actual, expected, result)
SELECT '&run', 'G4', '동결 뒤 바뀐 이전 시스템 항목 수', COUNT(*), '0',
       CASE WHEN COUNT(*) = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM (SELECT '고객 수' item, COUNT(*) val FROM asis.cust_mst
        UNION ALL SELECT '계좌 수', COUNT(*) FROM asis.acct_mst
        UNION ALL SELECT '잔액 합계', SUM(bal) FROM asis.acct_mst
        UNION ALL SELECT '거래 내역 수', COUNT(*) FROM asis.trx_hist
        UNION ALL SELECT '마지막 거래일', MAX(TO_NUMBER(trx_dt)) FROM asis.trx_hist) cur
  JOIN cutover_snapshot s ON s.snap_tag = 'FREEZE' AND s.item = cur.item
 WHERE s.val <> cur.val;

-- G5: 이행과 검증이 목표 시간 안에 끝났다.
INSERT INTO go_nogo_result (run_tag, crit_id, criterion, actual, expected, result)
SELECT '&run', 'G5', '이행과 검증 소요 시간(초)', TO_CHAR(ROUND(sec, 1), 'FM990.0'), '&target 이하',
       CASE WHEN sec <= &target AND cnt = 10 THEN 'PASS' ELSE 'FAIL' END
  FROM (SELECT COUNT(ended_at) cnt,
               SUM(EXTRACT(MINUTE FROM (ended_at - started_at)) * 60
                 + EXTRACT(SECOND FROM (ended_at - started_at))) sec
          FROM rehearsal_log WHERE run_tag = '&run');

-- G6: 이행 중 오류 테이블에 기록된 행이 없다.
INSERT INTO go_nogo_result (run_tag, crit_id, criterion, actual, expected, result)
SELECT '&run', 'G6', '이행 오류 행 수', n, '0', CASE WHEN n = 0 THEN 'PASS' ELSE 'FAIL' END
  FROM (SELECT (SELECT COUNT(*) FROM err$_customer WHERE ora_err_tag$ = '&run')
             + (SELECT COUNT(*) FROM err$_account WHERE ora_err_tag$ = '&run') n FROM dual);
COMMIT;

COLUMN crit_id   FORMAT A5
COLUMN criterion FORMAT A40
COLUMN actual    FORMAT A8
COLUMN expected  FORMAT A10
COLUMN result    FORMAT A6
SELECT crit_id, criterion, actual, expected, result
  FROM go_nogo_result WHERE run_tag = '&run' ORDER BY crit_id;
SELECT CASE WHEN COUNT(CASE WHEN result = 'FAIL' THEN 1 END) = 0 THEN 'GO' ELSE 'NO-GO' END decision
  FROM go_nogo_result WHERE run_tag = '&run';
