-- 대사 실행: 대사할 영업일의 불일치를 recon_result 에 넣고 출력한다.
-- 실행하기 전에 치환 변수 prev(직전 영업일)와 biz(대사할 영업일)를 DEFINE 으로 정한다.
SET VERIFY OFF FEEDBACK OFF LINESIZE 200 NUMWIDTH 15
DELETE FROM recon_result WHERE biz_date = '&biz';

-- 1. 총계 대사: 직전 영업일 잔액 합계 + 당일 입출금 순액 = 당일 잔액 합계
INSERT INTO recon_result (biz_date, check_name, target_key, expected, actual)
SELECT '&biz', 'TOTAL', 'ALL', p.total + NVL(h.net, 0), t.total
FROM (SELECT SUM(balance) total FROM daily_balance WHERE biz_date = '&prev') p,
     (SELECT SUM(balance) total FROM daily_balance WHERE biz_date = '&biz') t,
     (SELECT SUM(CASE dc_type WHEN 'D' THEN amount ELSE -amount END) net
      FROM tx_history WHERE biz_date = '&biz') h
WHERE p.total + NVL(h.net, 0) <> t.total;

-- 2. 계좌별 대사: 계좌마다 직전 영업일 잔액 + 당일 순액 = 당일 잔액
INSERT INTO recon_result (biz_date, check_name, target_key, expected, actual)
SELECT '&biz', 'ACCOUNT_BALANCE', t.account_no, NVL(p.balance, 0) + NVL(h.net, 0), t.balance
FROM daily_balance t
LEFT JOIN daily_balance p ON p.biz_date = '&prev' AND p.account_no = t.account_no
LEFT JOIN (SELECT account_no, SUM(CASE dc_type WHEN 'D' THEN amount ELSE -amount END) net
           FROM tx_history WHERE biz_date = '&biz' GROUP BY account_no) h ON h.account_no = t.account_no
WHERE t.biz_date = '&biz'
  AND NVL(p.balance, 0) + NVL(h.net, 0) <> t.balance;

-- 3. 잔액 연속성 점검: 계좌의 현재 잔액 = 마지막 거래 내역의 거래 후 잔액
INSERT INTO recon_result (biz_date, check_name, target_key, expected, actual)
SELECT '&biz', 'LAST_BALANCE', a.account_no, l.balance_after, a.balance
FROM account a
JOIN (SELECT account_no, MAX(balance_after) KEEP (DENSE_RANK LAST ORDER BY history_id) balance_after
      FROM tx_history GROUP BY account_no) l ON l.account_no = a.account_no
WHERE a.balance <> l.balance_after;

-- 4. 거래 로그와 거래 내역 대사: 정상 처리된 입출금 거래는 거래 내역이 있어야 하고, 그 반대도 같다
INSERT INTO recon_result (biz_date, check_name, target_key)
SELECT '&biz', 'LOG_NO_HISTORY', l.guid
FROM tx_log l
WHERE l.biz_date = '&biz' AND l.result_code = '0000'
  AND l.tx_code IN ('AC2001', 'AC2002', 'AC3001')
  AND l.result_message <> '이미 처리된 거래입니다'
  AND NOT EXISTS (SELECT 1 FROM tx_history h WHERE h.guid = l.guid);

INSERT INTO recon_result (biz_date, check_name, target_key)
SELECT DISTINCT '&biz', 'HISTORY_NO_LOG', h.guid
FROM tx_history h
WHERE h.biz_date = '&biz'
  AND NOT EXISTS (SELECT 1 FROM tx_log l WHERE l.guid = h.guid AND l.result_code = '0000');
COMMIT;

-- 총계 요약: 맞더라도 세 값을 보고서에 남긴다.
COLUMN prev_total HEADING '직전 잔액 합계'
COLUMN net HEADING '당일 순액'
COLUMN biz_total HEADING '당일 잔액 합계'
SELECT (SELECT SUM(balance) FROM daily_balance WHERE biz_date = '&prev') prev_total,
       (SELECT NVL(SUM(CASE dc_type WHEN 'D' THEN amount ELSE -amount END), 0)
        FROM tx_history WHERE biz_date = '&biz') net,
       (SELECT SUM(balance) FROM daily_balance WHERE biz_date = '&biz') biz_total
FROM dual;

SET FEEDBACK ON
COLUMN check_name FORMAT A16
COLUMN target_key FORMAT A20
SELECT check_name, target_key, expected, actual, actual - expected AS diff
FROM recon_result WHERE biz_date = '&biz' ORDER BY check_name, target_key;
