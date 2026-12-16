-- 이전 시스템의 보통예금 결산이자 처리를 흉내 낸다. 계좌를 하나씩 읽어 계산하는 PL/SQL이다. ASIS로 접속해 실행한다.
-- 이율은 기준일에 적용 중인 이율 하나로 계산하고, 원 미만은 반올림한다.
-- 다시 실행할 때는 int_stl 과 int_rt 를 DROP TABLE … PURGE 로 지운 뒤 실행한다.
CREATE TABLE int_rt (
  prd_cd        CHAR(3)     NOT NULL,
  aply_strt_dt  VARCHAR2(8) NOT NULL,
  int_rt        NUMBER(6,3) NOT NULL,
  CONSTRAINT pk_int_rt PRIMARY KEY (prd_cd, aply_strt_dt)
);
INSERT INTO int_rt VALUES ('101', '20150101', 0.1);
INSERT INTO int_rt VALUES ('101', '20260401', 0.2);

CREATE TABLE int_stl (
  acct_no   VARCHAR2(14) NOT NULL,
  base_dt   VARCHAR2(8)  NOT NULL,
  strt_dt   VARCHAR2(8),
  end_dt    VARCHAR2(8),
  jeoksu    NUMBER(20),
  int_rt    NUMBER(6,3),
  int_amt   NUMBER(15),
  itax_amt  NUMBER(15),
  ltax_amt  NUMBER(15),
  CONSTRAINT pk_int_stl PRIMARY KEY (acct_no, base_dt)
);

CREATE OR REPLACE PROCEDURE p_int_stl (p_base_dt VARCHAR2, p_from_dt VARCHAR2, p_to_dt VARCHAR2) AS
  v_strt  VARCHAR2(8);
  v_bal   NUMBER;
  v_js    NUMBER;
  v_rt    NUMBER;
  v_int   NUMBER;
  v_itax  NUMBER;
  v_prev  DATE;
BEGIN
  DELETE FROM int_stl WHERE base_dt = p_base_dt;
  SELECT int_rt INTO v_rt FROM int_rt
   WHERE prd_cd = '101'
     AND aply_strt_dt = (SELECT MAX(aply_strt_dt) FROM int_rt WHERE prd_cd = '101' AND aply_strt_dt <= p_base_dt);
  FOR a IN (SELECT acct_no, open_dt FROM acct_mst
             WHERE prd_cd = '101' AND open_dt <= p_to_dt
               AND (cls_dt IS NULL OR cls_dt > p_to_dt)) LOOP
    v_strt := GREATEST(p_from_dt, a.open_dt);
    v_prev := TO_DATE(v_strt, 'YYYYMMDD');
    -- 계산 시작일 전날까지의 마지막 거래 후 잔액이 시작 잔액이다.
    SELECT NVL(MAX(aft_bal) KEEP (DENSE_RANK LAST ORDER BY trx_dt, trx_seq), 0) INTO v_bal
      FROM trx_hist WHERE acct_no = a.acct_no AND trx_dt < v_strt;
    v_js := 0;
    -- 기간 안의 거래를 하나씩 읽으며, 직전 잔액 x 유지된 일수를 적수에 더한다.
    FOR t IN (SELECT trx_dt, aft_bal FROM trx_hist
               WHERE acct_no = a.acct_no AND trx_dt BETWEEN v_strt AND p_to_dt
               ORDER BY trx_dt, trx_seq) LOOP
      v_js   := v_js + v_bal * (TO_DATE(t.trx_dt, 'YYYYMMDD') - v_prev);
      v_bal  := t.aft_bal;
      v_prev := TO_DATE(t.trx_dt, 'YYYYMMDD');
    END LOOP;
    v_js   := v_js + v_bal * (TO_DATE(p_to_dt, 'YYYYMMDD') + 1 - v_prev);
    v_int  := ROUND(v_js * v_rt / 36500);
    v_itax := TRUNC(v_int * 0.14, -1);
    INSERT INTO int_stl VALUES (a.acct_no, p_base_dt, v_strt, p_to_dt, v_js, v_rt,
                                v_int, v_itax, TRUNC(v_itax * 0.1, -1));
  END LOOP;
  COMMIT;
END;
/
SHOW ERRORS

-- 새 시스템에서 결과를 비교할 수 있게 조회 권한을 부여한다.
GRANT SELECT ON int_stl TO tobe;
