-- 두 시점의 이전 시스템 건수와 금액 합계를 비교한다. TOBE로 접속해 실행한다.
DEFINE snap1 = 'FREEZE'
DEFINE snap2 = 'ROLLBACK'
SET VERIFY OFF LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN item   FORMAT A14
COLUMN val1   FORMAT A20 JUSTIFY RIGHT
COLUMN val2   FORMAT A20 JUSTIFY RIGHT
COLUMN result FORMAT A6
SELECT a.item, LPAD(TO_CHAR(a.val), 20) val1, LPAD(TO_CHAR(b.val), 20) val2,
       CASE WHEN a.val = b.val THEN 'SAME' ELSE 'DIFF' END result
  FROM cutover_snapshot a
  JOIN cutover_snapshot b ON b.snap_tag = '&snap2' AND b.item = a.item
 WHERE a.snap_tag = '&snap1'
 ORDER BY a.item;
