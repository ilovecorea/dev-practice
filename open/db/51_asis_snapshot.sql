-- 이전 시스템의 건수와 금액 합계를 CUTOVER_SNAPSHOT 에 기록한다. TOBE로 접속해 실행한다.
-- 동결 직후에는 FREEZE, 되돌린 뒤에는 ROLLBACK 처럼 시점 이름을 바꿔 실행한다.
DEFINE snap = 'FREEZE'
SET VERIFY OFF FEEDBACK OFF
DELETE FROM cutover_snapshot WHERE snap_tag = '&snap';
INSERT INTO cutover_snapshot (snap_tag, item, val)
SELECT '&snap', '고객 수', COUNT(*) FROM asis.cust_mst
UNION ALL SELECT '&snap', '계좌 수', COUNT(*) FROM asis.acct_mst
UNION ALL SELECT '&snap', '잔액 합계', SUM(bal) FROM asis.acct_mst
UNION ALL SELECT '&snap', '거래 내역 수', COUNT(*) FROM asis.trx_hist
UNION ALL SELECT '&snap', '마지막 거래일', MAX(TO_NUMBER(trx_dt)) FROM asis.trx_hist;
COMMIT;
SET FEEDBACK ON
COLUMN item FORMAT A14
COLUMN val  FORMAT A20 JUSTIFY RIGHT
SELECT item, LPAD(CASE WHEN item = '마지막 거래일' THEN TO_CHAR(val)
                       ELSE TO_CHAR(val, 'FM999,999,999,999,999') END, 20) val
  FROM cutover_snapshot WHERE snap_tag = '&snap' ORDER BY item;
