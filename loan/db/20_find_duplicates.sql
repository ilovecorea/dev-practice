-- 중복 고객 찾기. CUST 사용자로 접속해 실행한다.
SET LINESIZE 150
SET PAGESIZE 100
ALTER SESSION SET NLS_DATE_FORMAT = 'YYYY-MM-DD';
COLUMN customer_no FORMAT A11
COLUMN no_a FORMAT A11
COLUMN no_b FORMAT A11
COLUMN customer_name FORMAT A10
COLUMN rn_masked FORMAT A14
COLUMN phone FORMAT A14
COLUMN address FORMAT A24

PROMPT [1] 실명번호 해시가 같은 고객(같은 사람)
SELECT c.customer_no, c.customer_name, c.rn_masked, c.phone, c.address, c.registered_at
  FROM customer c
 WHERE c.status = 'ACTIVE'
   AND c.rn_hash IN (SELECT rn_hash FROM customer WHERE status = 'ACTIVE'
                      GROUP BY rn_hash HAVING COUNT(*) > 1)
 ORDER BY c.rn_hash, c.registered_at;

PROMPT [2] 이름과 생년월일만 같은 고객(확인이 필요한 후보)
SELECT a.customer_no AS no_a, b.customer_no AS no_b, a.customer_name, a.birth_date,
       CASE WHEN a.rn_hash = b.rn_hash THEN 'SAME' ELSE 'DIFF' END AS rn
  FROM customer a
  JOIN customer b
    ON a.customer_name = b.customer_name
   AND a.birth_date = b.birth_date
   AND a.customer_no < b.customer_no
 WHERE a.status = 'ACTIVE' AND b.status = 'ACTIVE'
 ORDER BY a.customer_no;
