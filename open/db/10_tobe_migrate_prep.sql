-- 이행 오류를 기록할 테이블과, 거래 내역 이행의 원본이 되는 뷰를 만든다. TOBE로 접속해 실행한다.
EXEC DBMS_ERRLOG.CREATE_ERROR_LOG('CUSTOMER')
EXEC DBMS_ERRLOG.CREATE_ERROR_LOG('ACCOUNT')

-- 2편 표 6의 매핑을 그대로 옮긴 뷰. 이행된 계좌의 거래 내역만 대상으로 한다.
CREATE OR REPLACE VIEW v_trx_src AS
SELECT t.acct_no                                          AS account_no,
       t.trx_seq                                          AS seq,
       TO_DATE(t.trx_dt || t.trx_tm, 'YYYYMMDDHH24MISS')  AS transacted_at,
       m.tobe_code                                        AS type,
       t.trx_amt                                          AS amount,
       t.aft_bal                                          AS balance_after,
       t.cncl_yn                                          AS cancelled
  FROM asis.trx_hist t
  JOIN code_map m ON m.code_group = 'TRX_CD' AND m.asis_code = t.trx_cd
 WHERE EXISTS (SELECT 1 FROM account a WHERE a.account_no = t.acct_no);
