-- 1거래일 동안 같은 거래자의 현금 거래를 지급과 영수로 나눠 합산하고, 기준금액과 비교한다.
-- 금융 업무 규정 실습 4편 "1거래일 합산과 분할거래 조회하기" 절에서 쓴다. 13번으로 거래를 넣은 뒤 조회한다.
-- RULEBOOK 계정으로 실행한다.
SET LINESIZE 120
COLUMN party_key FORMAT A9
COLUMN tx_date FORMAT A10
COLUMN direction FORMAT A4
COLUMN ctr FORMAT A4
-- 합산 제외 거래(exclude_code가 있는 거래)는 total에 넣지 않고 excluded에 따로 보여 준다.
-- total이 기준금액 이상이면 보고 대상이다. 기준금액은 거래일에 시행 중인 값을 쓴다
SELECT d.party_key, TO_CHAR(d.tx_date, 'YYYY-MM-DD') AS tx_date, d.direction,
       d.total, d.excluded, p.param_value AS threshold,
       CASE WHEN d.total >= p.param_value THEN '보고' ELSE '-' END AS ctr
  FROM (SELECT party_key, tx_date, direction,
               SUM(CASE WHEN exclude_code IS NULL THEN amount ELSE 0 END) AS total,
               SUM(CASE WHEN exclude_code IS NOT NULL THEN amount ELSE 0 END) AS excluded
          FROM cash_tx
         GROUP BY party_key, tx_date, direction) d
  JOIN reg_param p ON p.param_code = 'CTR_THRESHOLD'
                  AND d.tx_date BETWEEN p.eff_from AND NVL(p.eff_to, DATE '9999-12-31')
 ORDER BY d.party_key, d.tx_date, d.direction;

-- 기준금액 바로 아래의 현금 영수가 여러 거래일 이어지면 분할거래 검토 대상으로 표시한다.
-- 비율, 기간, 일수는 aml_policy의 내부 기준이고, 기준일은 base_date로 넘긴다.
-- tx_date > 기준일 - SPLIT_DAYS 이므로 기준일을 포함해 SPLIT_DAYS일 동안을 본다.
SET VERIFY OFF
DEFINE base_date = 2026-12-09
COLUMN days FORMAT 9999
COLUMN branches FORMAT 9999
WITH daily AS (
  SELECT party_key, tx_date, SUM(amount) AS total
    FROM cash_tx
   WHERE direction = '영수' AND exclude_code IS NULL
   GROUP BY party_key, tx_date
), near AS (
  -- 하루 합계가 기준금액의 SPLIT_LOWER_PCT% 이상이고 기준금액 미만인 날
  SELECT d.*
    FROM daily d
    JOIN reg_param p ON p.param_code = 'CTR_THRESHOLD'
                    AND d.tx_date BETWEEN p.eff_from AND NVL(p.eff_to, DATE '9999-12-31')
   WHERE d.total >= p.param_value * (SELECT policy_value FROM aml_policy WHERE policy_code = 'SPLIT_LOWER_PCT') / 100
     AND d.total <  p.param_value
     AND d.tx_date >  DATE '&base_date' - (SELECT policy_value FROM aml_policy WHERE policy_code = 'SPLIT_DAYS')
     AND d.tx_date <= DATE '&base_date'
)
-- 거래자별로 해당 일수(days)와 그날 거래한 지점 수(branches)를 세고, 일수가 SPLIT_COUNT 이상인 거래자만 남긴다
SELECT n.party_key, COUNT(*) AS days,
       (SELECT COUNT(DISTINCT c.branch_code)
          FROM cash_tx c JOIN near k ON k.party_key = c.party_key AND k.tx_date = c.tx_date
         WHERE c.party_key = n.party_key AND c.direction = '영수' AND c.exclude_code IS NULL) AS branches,
       TO_CHAR(MIN(n.tx_date), 'YYYY-MM-DD') AS first_day, TO_CHAR(MAX(n.tx_date), 'YYYY-MM-DD') AS last_day,
       SUM(n.total) AS total
  FROM near n
 GROUP BY n.party_key
HAVING COUNT(*) >= (SELECT policy_value FROM aml_policy WHERE policy_code = 'SPLIT_COUNT');
