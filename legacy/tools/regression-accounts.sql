-- 회귀 검증용 계좌 300개를 만든다. LEGACY로 접속해 실행한다.
-- 계좌번호는 19로 시작하고, 이름 길이, 상품, 상태, 가입일, 잔액이 계좌마다 다르다.
DELETE FROM tx_hst  WHERE acct_no LIKE '19%';
DELETE FROM acct_mst WHERE acct_no LIKE '19%';
INSERT INTO acct_mst (acct_no, cust_nm, prod_cd, bal, open_dt, mtrt_dt, acct_st, last_tx_dt)
SELECT '19' || LPAD(n, 12, '0'),
       SUBSTR('김이박최정강조윤장임', MOD(n, 10) + 1, 1)
         || SUBSTR('민서지현수영하은준우', MOD(n * 3, 10) + 1, MOD(n, 3) + 1),
       CASE WHEN MOD(n, 10) = 0 THEN '01' WHEN MOD(n, 10) = 5 THEN '08' ELSE '07' END,
       MOD(n * 7919 * 104729, 99999989) + 1,
       open_dt,
       CASE WHEN MOD(n, 10) = 0 THEN NULL
            ELSE TO_CHAR(ADD_MONTHS(TO_DATE(open_dt, 'YYYYMMDD'), 12), 'YYYYMMDD') END,
       CASE WHEN MOD(n, 25) = 0 THEN '9' ELSE '1' END,
       open_dt
FROM (SELECT LEVEL n,
             TO_CHAR(DATE '2023-01-01' + MOD(LEVEL * 37, 1400), 'YYYYMMDD') open_dt
      FROM dual CONNECT BY LEVEL <= 300);
-- 윤일에 가입한 계좌를 하나 더 만든다
INSERT INTO acct_mst VALUES ('19000000000301', '윤이월', '07', 12345678, '20240229', '20250228', '1', '20240229');
COMMIT;
SELECT prod_cd, acct_st, COUNT(*) FROM acct_mst WHERE acct_no LIKE '19%' GROUP BY prod_cd, acct_st ORDER BY 1, 2;
