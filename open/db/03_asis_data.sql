-- 이전 시스템(ASIS)에 실습 데이터를 만든다. 고객 10만 명, 계좌 15만 개와 그 거래 내역이다.
-- DBMS_RANDOM.SEED로 시작값을 고정해, 누가 실행해도 같은 데이터가 만들어진다.
SET FEEDBACK OFF
INSERT INTO cmm_cd VALUES ('CUST_TP', '1', '개인');
INSERT INTO cmm_cd VALUES ('CUST_TP', '2', '법인');
INSERT INTO cmm_cd VALUES ('PRD_CD', '101', '보통예금');
INSERT INTO cmm_cd VALUES ('PRD_CD', '201', '정기예금');
INSERT INTO cmm_cd VALUES ('PRD_CD', '301', '정기적금');
INSERT INTO cmm_cd VALUES ('ACCT_ST', '1', '정상');
INSERT INTO cmm_cd VALUES ('ACCT_ST', '8', '지급정지');
INSERT INTO cmm_cd VALUES ('ACCT_ST', '9', '해지');
INSERT INTO cmm_cd VALUES ('TRX_CD', '10', '입금');
INSERT INTO cmm_cd VALUES ('TRX_CD', '20', '출금');
COMMIT;
SET FEEDBACK ON
SET TIMING ON

DECLARE
  c_customers CONSTANT PLS_INTEGER := 100000;
  c_accounts  CONSTANT PLS_INTEGER := 150000;
  c_last_day  CONSTANT DATE := DATE '2026-12-08';
  TYPE t_hist IS TABLE OF trx_hist%ROWTYPE INDEX BY PLS_INTEGER;
  h      t_hist;
  n      PLS_INTEGER := 0;
  sn     CONSTANT VARCHAR2(40 CHAR) := '김이박최정강조윤장임한오서신권황안송류홍';
  gn     CONSTANT VARCHAR2(60 CHAR) := '민서준도윤하지우현수영진호은예성재경태연아';
  v_name VARCHAR2(50);
  v_prd  CHAR(3);
  v_st   CHAR(1);
  v_open DATE;
  v_dt   DATE;
  v_bal  NUMBER;
  v_amt  NUMBER;
  v_cnt  PLS_INTEGER;
  v_cd   CHAR(2);
  v_cls  VARCHAR2(8);

  PROCEDURE add_hist(p_acct VARCHAR2, p_seq PLS_INTEGER, p_dt DATE, p_cd CHAR, p_amt NUMBER, p_bal NUMBER) IS
  BEGIN
    n := n + 1;
    h(n).acct_no := p_acct;  h(n).trx_seq := p_seq;
    h(n).trx_dt  := TO_CHAR(p_dt, 'YYYYMMDD');
    h(n).trx_tm  := TO_CHAR(TRUNC(SYSDATE) + DBMS_RANDOM.VALUE(9, 18) / 24, 'HH24MISS');
    h(n).trx_cd  := p_cd;    h(n).trx_amt := p_amt;
    h(n).aft_bal := p_bal;   h(n).cncl_yn := 'N';
  END;

  PROCEDURE flush IS
  BEGIN
    FORALL i IN 1 .. n INSERT INTO trx_hist VALUES h(i);
    h.DELETE; n := 0;
  END;
BEGIN
  DBMS_RANDOM.SEED(20261209);

  -- 고객: 95%는 개인, 5%는 법인이다.
  FOR i IN 1 .. c_customers LOOP
    v_name := SUBSTR(sn, TRUNC(DBMS_RANDOM.VALUE(1, 21)), 1)
           || SUBSTR(gn, TRUNC(DBMS_RANDOM.VALUE(1, 21)), 1)
           || SUBSTR(gn, TRUNC(DBMS_RANDOM.VALUE(1, 21)), 1);
    IF DBMS_RANDOM.VALUE < 0.95 THEN
      INSERT INTO cust_mst VALUES ('C' || LPAD(i, 9, '0'), v_name,
        TO_CHAR(DATE '1950-01-01' + TRUNC(DBMS_RANDOM.VALUE(0, 20000)), 'YYYYMMDD'), '1',
        TO_CHAR(DATE '2010-01-01' + TRUNC(DBMS_RANDOM.VALUE(0, 3650)), 'YYYYMMDD'));
    ELSE
      INSERT INTO cust_mst VALUES ('C' || LPAD(i, 9, '0'), v_name || '상사', NULL, '2',
        TO_CHAR(DATE '2010-01-01' + TRUNC(DBMS_RANDOM.VALUE(0, 3650)), 'YYYYMMDD'));
    END IF;
  END LOOP;

  -- 계좌와 거래 내역: 보통예금 60%, 정기예금 25%, 정기적금 15%다.
  FOR i IN 1 .. c_accounts LOOP
    v_amt := DBMS_RANDOM.VALUE;
    v_prd := CASE WHEN v_amt < 0.60 THEN '101' WHEN v_amt < 0.85 THEN '201' ELSE '301' END;
    v_open := DATE '2015-01-01' + TRUNC(DBMS_RANDOM.VALUE(0, 4200));
    v_st := CASE WHEN DBMS_RANDOM.VALUE < 0.10 THEN '9' WHEN DBMS_RANDOM.VALUE < 0.01 THEN '8' ELSE '1' END;
    v_bal := 0; v_cls := NULL;

    IF v_prd = '101' THEN
      v_cnt := TRUNC(DBMS_RANDOM.VALUE(5, 41));
      v_dt := v_open;
      FOR k IN 1 .. v_cnt LOOP
        v_amt := TRUNC(DBMS_RANDOM.VALUE(1, 500)) * 1000;
        IF k > 1 AND DBMS_RANDOM.VALUE < 0.45 AND v_bal >= v_amt THEN
          v_cd := '20'; v_bal := v_bal - v_amt;
        ELSE
          v_cd := '10'; v_bal := v_bal + v_amt;
        END IF;
        add_hist('110' || LPAD(i, 9, '0'), k, v_dt, v_cd, v_amt, v_bal);
        v_dt := LEAST(v_dt + TRUNC(DBMS_RANDOM.VALUE(0, (c_last_day - v_open) / v_cnt * 2)), c_last_day);
      END LOOP;
    ELSIF v_prd = '201' THEN
      v_cnt := 1;
      v_bal := TRUNC(DBMS_RANDOM.VALUE(100, 5000)) * 10000;
      add_hist('110' || LPAD(i, 9, '0'), 1, v_open, '10', v_bal, v_bal);
      v_dt := v_open;
    ELSE
      v_amt := TRUNC(DBMS_RANDOM.VALUE(1, 11)) * 100000;
      v_cnt := LEAST(12, TRUNC(MONTHS_BETWEEN(c_last_day, v_open)) + 1);
      FOR k IN 1 .. v_cnt LOOP
        v_dt := ADD_MONTHS(v_open, k - 1);
        v_bal := v_bal + v_amt;
        add_hist('110' || LPAD(i, 9, '0'), k, v_dt, '10', v_amt, v_bal);
      END LOOP;
    END IF;

    -- 해지 계좌는 잔액 전부를 출금하는 거래로 끝난다.
    IF v_st = '9' THEN
      v_dt := LEAST(v_dt + TRUNC(DBMS_RANDOM.VALUE(1, 60)), c_last_day);
      add_hist('110' || LPAD(i, 9, '0'), v_cnt + 1, v_dt, '20', v_bal, 0);
      v_bal := 0; v_cls := TO_CHAR(v_dt, 'YYYYMMDD');
    END IF;

    INSERT INTO acct_mst VALUES ('110' || LPAD(i, 9, '0'),
      'C' || LPAD(TRUNC(DBMS_RANDOM.VALUE(1, c_customers + 1)), 9, '0'),
      v_prd, v_st, TO_CHAR(v_open, 'YYYYMMDD'), v_cls, v_bal,
      LPAD(TRUNC(DBMS_RANDOM.VALUE(1, 41)) * 10, 4, '0'));

    IF n >= 10000 THEN flush; END IF;
  END LOOP;
  flush;
  COMMIT;
END;
/

-- 4편 데이터 정제에서 찾아낼 잘못된 데이터를 섞어 둔다.
UPDATE acct_mst SET open_dt = '00000000'  WHERE MOD(TO_NUMBER(SUBSTR(acct_no, 4)), 5000) = 7;
UPDATE acct_mst SET cust_no = 'C99999' || SUBSTR(acct_no, -4) WHERE MOD(TO_NUMBER(SUBSTR(acct_no, 4)), 12500) = 11;
UPDATE acct_mst SET bal = bal + 1000      WHERE MOD(TO_NUMBER(SUBSTR(acct_no, 4)), 30000) = 13 AND acct_st = '1';
UPDATE cust_mst SET cust_nm = cust_nm || ' ' WHERE MOD(TO_NUMBER(SUBSTR(cust_no, 2)), 5000) = 17;
UPDATE cust_mst SET birth_dt = '19990231' WHERE MOD(TO_NUMBER(SUBSTR(cust_no, 2)), 12500) = 19 AND cust_tp = '1';
COMMIT;
