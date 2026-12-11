-- 고객확인 결과, 고객확인 기록이 없는 계좌, 7일 합산 연결거래를 조회한다.
-- 금융 업무 규정 실습 3편 "고객확인 결과와 연결거래 조회하기" 절에서 쓴다. CddDemo를 실행한 뒤 조회한다.
-- RULEBOOK 계정으로 실행한다.
SET LINESIZE 120
COLUMN cust_no FORMAT A7
COLUMN grade FORMAT A5
COLUMN result FORMAT A6
COLUMN reason FORMAT A28
COLUMN acct_no FORMAT A14
-- 고객확인 결과와 그 기록으로 개설한 계좌. 거절된 고객은 계좌 번호가 비어 있다
SELECT r.cust_no, r.risk_grade AS grade, r.result, TO_CHAR(r.next_review, 'YYYY-MM-DD') AS next_review,
       r.reason, a.acct_no
  FROM cdd_record r
  LEFT JOIN account a ON a.cdd_id = r.cdd_id
 ORDER BY r.cdd_id;

-- 고객확인 기록 없이 개설된 계좌(기존고객)
SELECT acct_no, cust_no, TO_CHAR(opened_at, 'YYYY-MM-DD') AS opened
  FROM account
 WHERE cdd_id IS NULL;

-- 거래일을 포함한 7일 동안 같은 사람의 일회성 금융거래를 합산해 기준금액 이상이면 표시한다
-- RANGE BETWEEN 6 PRECEDING AND CURRENT ROW 는 행 수가 아니라 날짜로 범위를 잡는다. 6일 전부터 그날까지다.
-- 기준금액은 거래일에 시행 중인 값을 reg_param에서 읽는다
COLUMN party_key FORMAT A9
COLUMN tx_date FORMAT A10
COLUMN cdd FORMAT A4
SELECT t.party_key, TO_CHAR(t.tx_date, 'YYYY-MM-DD') AS tx_date, t.amount,
       SUM(t.amount) OVER (PARTITION BY t.party_key ORDER BY t.tx_date
                           RANGE BETWEEN 6 PRECEDING AND CURRENT ROW) AS sum_7d,
       CASE WHEN SUM(t.amount) OVER (PARTITION BY t.party_key ORDER BY t.tx_date
                                     RANGE BETWEEN 6 PRECEDING AND CURRENT ROW) >= p.param_value
            THEN '필요' ELSE '-' END AS cdd
  FROM onetime_tx t
  JOIN reg_param p ON p.param_code = 'CDD_ONETIME_KRW'
                  AND t.tx_date BETWEEN p.eff_from AND NVL(p.eff_to, DATE '9999-12-31')
 ORDER BY t.party_key, t.tx_date;
