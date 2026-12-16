-- FAIL이 나온 검증 항목의 원인 행을 찾는다. TOBE로 접속해 실행한다.
DEFINE run = 'RUN2'
SET VERIFY OFF LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN kind      FORMAT A16
COLUMN key_value FORMAT A16
COLUMN asis_val  FORMAT A16
COLUMN tobe_val  FORMAT A16
-- 잔액이 다른 계좌
SELECT 'ACCOUNT.BALANCE' kind, a.acct_no key_value, TO_CHAR(a.bal) asis_val, TO_CHAR(n.balance) tobe_val
  FROM asis.acct_mst a JOIN account n ON n.account_no = a.acct_no
 WHERE n.balance <> a.bal
UNION ALL
-- 정제 기록에 없는데 이름이 다른 고객
SELECT 'CUSTOMER.NAME', c.cust_no, c.cust_nm, n.customer_name
  FROM asis.cust_mst c JOIN customer n ON n.legacy_cust_no = c.cust_no
 WHERE n.customer_name <> c.cust_nm
   AND NOT EXISTS (SELECT 1 FROM cleanse_list l
                    WHERE l.run_tag = '&run' AND l.rule_id = 'R01' AND l.key_value = c.cust_no)
UNION ALL
-- 이전 시스템에만 있는 거래
SELECT 'TRX.MISSING', acct_no || '-' || trx_seq, TO_CHAR(trx_amt), NULL
  FROM (SELECT acct_no, trx_seq, trx_amt FROM asis.trx_hist t
         WHERE NOT EXISTS (SELECT 1 FROM cleanse_list l
                            WHERE l.run_tag = '&run' AND l.action = 'EXCL' AND l.key_value = t.acct_no)
           AND NOT EXISTS (SELECT 1 FROM account_transaction x
                            WHERE x.account_no = t.acct_no AND x.seq = t.trx_seq));
