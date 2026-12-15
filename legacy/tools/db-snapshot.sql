-- 입금 뒤 계좌와 거래 내역을 대조용으로 출력한다. LEGACY로 접속해 실행한다.
-- 실행할 때마다 달라지는 거래 시각(tx_tm), 거래 고유키(tx_key), 등록 일시(reg_dtm)는 뺀다.
SET DEFINE OFF PAGESIZE 0 FEEDBACK OFF HEADING OFF TRIMSPOOL ON TRIMOUT ON LINESIZE 300
SELECT 'ACCT' || CHR(9) || acct_no || CHR(9) || bal || CHR(9) || acct_st || CHR(9) || last_tx_dt
FROM acct_mst ORDER BY acct_no;
SELECT 'TX' || CHR(9) || acct_no || CHR(9) || tx_seq || CHR(9) || tx_dt || CHR(9) || tx_cd
       || CHR(9) || tx_amt || CHR(9) || aft_bal
FROM tx_hst ORDER BY acct_no, tx_seq;
