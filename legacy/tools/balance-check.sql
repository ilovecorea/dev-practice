-- 입금 시험 계좌의 잔액과 거래 내역을 확인한다.
SET LINESIZE 200
SELECT bal FROM acct_mst WHERE acct_no = '11012345678901';
SELECT COUNT(*) AS cnt, SUM(tx_amt) AS amt, MAX(tx_seq) AS max_seq, MAX(aft_bal) AS max_aft_bal
  FROM tx_hst WHERE acct_no = '11012345678901';
