-- 해제하지 않은 제한이 있는 계좌의 잔액, 제한 금액, 지급 가능 금액
SET LINESIZE 150
SET PAGESIZE 100
COLUMN account_no FORMAT A12
COLUMN types FORMAT A12

SELECT a.account_no,
       a.balance,
       LISTAGG(r.restrict_type, ',') WITHIN GROUP (ORDER BY r.restrict_type) AS types,
       SUM(CASE WHEN t.scope = 'A' THEN 1 ELSE 0 END) AS all_cnt,
       NVL(SUM(CASE WHEN t.scope = 'M' THEN r.amount END), 0) AS limited,
       CASE WHEN SUM(CASE WHEN t.scope = 'A' THEN 1 ELSE 0 END) > 0 THEN 0
            ELSE GREATEST(a.balance - NVL(SUM(CASE WHEN t.scope = 'M' THEN r.amount END), 0), 0)
       END AS payable
  FROM account a
  JOIN account_restriction r ON r.account_no = a.account_no AND r.release_date IS NULL
  JOIN restriction_type t ON t.restrict_type = r.restrict_type
 GROUP BY a.account_no, a.balance
 ORDER BY a.account_no;

-- 해지된 계좌에 남은 제한(정상이면 행이 없다)
SELECT r.restriction_no, r.account_no, r.restrict_type
  FROM account_restriction r
  JOIN account a ON a.account_no = r.account_no
 WHERE a.status = 'C' AND r.release_date IS NULL;
