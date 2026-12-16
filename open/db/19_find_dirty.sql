-- 정제 규칙별로 ASIS의 정제 대상 건수를 센다. TOBE로 접속해 실행한다(ASIS 조회 권한 필요).
SET LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN rule_id FORMAT A7
COLUMN target  FORMAT A50
SELECT 'R01' rule_id, '고객 이름 끝에 공백이 있다' target, COUNT(*) cnt
  FROM asis.cust_mst WHERE cust_nm <> RTRIM(cust_nm)
UNION ALL
SELECT 'R02', '생년월일을 날짜로 바꿀 수 없다', COUNT(*)
  FROM asis.cust_mst WHERE birth_dt IS NOT NULL AND VALIDATE_CONVERSION(birth_dt AS DATE, 'YYYYMMDD') = 0
UNION ALL
SELECT 'R03', '개설일을 날짜로 바꿀 수 없다', COUNT(*)
  FROM asis.acct_mst WHERE VALIDATE_CONVERSION(open_dt AS DATE, 'YYYYMMDD') = 0
UNION ALL
SELECT 'R04', '계좌의 고객번호가 고객 테이블에 없다', COUNT(*)
  FROM asis.acct_mst a WHERE NOT EXISTS (SELECT 1 FROM asis.cust_mst c WHERE c.cust_no = a.cust_no)
UNION ALL
SELECT 'R05', '잔액이 마지막 거래의 거래 후 잔액과 다르다', COUNT(*)
  FROM asis.acct_mst a
  JOIN (SELECT acct_no, MAX(aft_bal) KEEP (DENSE_RANK LAST ORDER BY trx_seq) last_bal
          FROM asis.trx_hist GROUP BY acct_no) t ON t.acct_no = a.acct_no
 WHERE a.bal <> t.last_bal
UNION ALL
SELECT 'R06', '해지 계좌의 잔액이 0원이 아니다', COUNT(*)
  FROM asis.acct_mst WHERE acct_st = '9' AND bal <> 0
 ORDER BY 1;
