-- 잔액이 마지막 거래 뒤 잔액과 다른 계좌를 찾는다. TOBE로 접속해 실행한다.
DEFINE day = '2026-12-09'
SET VERIFY OFF LINESIZE 120 PAGESIZE 100 TAB OFF
COLUMN account_no FORMAT A14
SELECT a.account_no, a.balance, l.bal_after, a.balance - l.bal_after diff, l.last_seq
  FROM (SELECT account_no, MAX(seq) last_seq,
               MAX(balance_after) KEEP (DENSE_RANK LAST ORDER BY seq) bal_after
          FROM account_transaction
         WHERE transacted_at >= DATE '&day' AND transacted_at < DATE '&day' + 1
         GROUP BY account_no) l
  JOIN account a ON a.account_no = l.account_no
 WHERE a.balance <> l.bal_after
 ORDER BY a.account_no;
