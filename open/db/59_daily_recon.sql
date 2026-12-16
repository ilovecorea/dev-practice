-- 일 마감 대사: 온라인 거래 기록, 거래 내역, 계좌 잔액이 서로 맞는지 확인한다. TOBE로 접속해 실행한다.
-- 1~2: 온라인 거래 기록(기준 값)과 거래 내역(비교 값)의 입출금 건수와 순액(입금-출금)
-- 3: 계좌 잔액 합계의 증감(기준 값)과 거래 내역의 순액(비교 값)
-- 4: 당일 거래가 있는 계좌 수(기준 값)와, 그 가운데 잔액이 마지막 거래 뒤 잔액과 다른 계좌 수(비교 값)
DEFINE day = '2026-12-09'
SET VERIFY OFF LINESIZE 140 PAGESIZE 100 TAB OFF
COLUMN check_item FORMAT A28 HEADING '대사 항목'
COLUMN val1   FORMAT A18 JUSTIFY RIGHT HEADING '기준 값'
COLUMN val2   FORMAT A18 JUSTIFY RIGHT HEADING '비교 값'
COLUMN result FORMAT A6 HEADING '결과'
WITH
  -- 온라인 거래 기록에서 정상 처리된 입출금
  ol AS (SELECT COUNT(*) cnt,
                SUM(CASE trx_code WHEN 'DEPOSIT' THEN amount ELSE -amount END) net
           FROM online_trx_log
          WHERE result_code = '0000' AND trx_code IN ('DEPOSIT', 'WITHDRAW')),
  -- 거래 내역에 기록된 당일 입출금
  th AS (SELECT COUNT(*) cnt,
                SUM(CASE type WHEN 'DEPOSIT' THEN amount ELSE -amount END) net
           FROM account_transaction
          WHERE transacted_at >= DATE '&day' AND transacted_at < DATE '&day' + 1),
  -- 거래를 시작하기 전과 지금의 잔액 합계
  bal AS (SELECT (SELECT val FROM cutover_snapshot WHERE snap_tag = 'DAY-START' AND item = '잔액 합계') day_start,
                 (SELECT SUM(balance) FROM account) now FROM dual),
  -- 당일 거래가 있는 계좌의 잔액과 마지막 거래 뒤 잔액
  last_trx AS (SELECT account_no, MAX(balance_after) KEEP (DENSE_RANK LAST ORDER BY seq) bal_after
                 FROM account_transaction
                WHERE transacted_at >= DATE '&day' AND transacted_at < DATE '&day' + 1
                GROUP BY account_no),
  acct AS (SELECT COUNT(*) cnt, COUNT(CASE WHEN a.balance <> l.bal_after THEN 1 END) diff
             FROM last_trx l JOIN account a ON a.account_no = l.account_no)
SELECT '1. 입출금 건수' check_item, LPAD(ol.cnt, 18) val1, LPAD(th.cnt, 18) val2,
       CASE WHEN ol.cnt = th.cnt THEN 'PASS' ELSE 'FAIL' END result FROM ol, th
UNION ALL
SELECT '2. 입출금 순액', LPAD(TRIM(TO_CHAR(ol.net, '999,999,999,990')), 18), LPAD(TRIM(TO_CHAR(th.net, '999,999,999,990')), 18),
       CASE WHEN ol.net = th.net THEN 'PASS' ELSE 'FAIL' END FROM ol, th
UNION ALL
SELECT '3. 잔액 합계 증감', LPAD(TRIM(TO_CHAR(bal.now - bal.day_start, '999,999,999,990')), 18), LPAD(TRIM(TO_CHAR(th.net, '999,999,999,990')), 18),
       CASE WHEN bal.now - bal.day_start = th.net THEN 'PASS' ELSE 'FAIL' END FROM bal, th
UNION ALL
SELECT '4. 잔액 불일치 계좌', LPAD(acct.cnt, 18), LPAD(acct.diff, 18),
       CASE WHEN acct.diff = 0 THEN 'PASS' ELSE 'FAIL' END FROM acct;
