-- 오픈 첫날의 온라인 거래를 흉내 낸다. TOBE로 접속해 실행한다.
-- 09:00~18:00 사이에 거래 n건을 고르게 보내고, 14:00~14:30에는 출금 거래가 시스템 오류(E900)로 실패하게 한다.
DEFINE day = '2026-12-09'
DEFINE n = 20000
SET VERIFY OFF FEEDBACK OFF
DELETE FROM online_trx_log;
DELETE FROM sim_fault;
INSERT INTO sim_fault VALUES ('WITHDRAW', TO_DATE('&day 14:00', 'YYYY-MM-DD HH24:MI'),
                                          TO_DATE('&day 14:30', 'YYYY-MM-DD HH24:MI'));
-- 일 마감 대사에 쓰려고 거래를 시작하기 전의 잔액 합계를 기록한다.
DELETE FROM cutover_snapshot WHERE snap_tag = 'DAY-START';
INSERT INTO cutover_snapshot (snap_tag, item, val)
SELECT 'DAY-START', '잔액 합계', SUM(balance) FROM account;
COMMIT;

DECLARE
  TYPE t_list IS TABLE OF account.account_no%TYPE;
  v_active t_list;
  v_other  t_list;
  v_at     DATE;
  v_r      NUMBER;
  v_acct   account.account_no%TYPE;
BEGIN
  DBMS_RANDOM.SEED(20261209);
  SELECT account_no BULK COLLECT INTO v_active FROM account WHERE status = 'ACTIVE' ORDER BY account_no;
  SELECT account_no BULK COLLECT INTO v_other  FROM account WHERE status <> 'ACTIVE' ORDER BY account_no;
  FOR i IN 1 .. &n LOOP
    v_at := TO_DATE('&day 09:00', 'YYYY-MM-DD HH24:MI') + (i - 1) * (9 / 24) / &n;
    -- 거래의 2%는 해지·정지 계좌로 보낸다.
    IF DBMS_RANDOM.VALUE < 0.02 THEN
      v_acct := v_other(TRUNC(DBMS_RANDOM.VALUE(1, v_other.COUNT + 1)));
    ELSE
      v_acct := v_active(TRUNC(DBMS_RANDOM.VALUE(1, v_active.COUNT + 1)));
    END IF;
    v_r := DBMS_RANDOM.VALUE;
    IF v_r < 0.5 THEN
      p_online_trx('INQUIRY', v_acct, NULL, v_at);
    ELSIF v_r < 0.75 THEN
      p_online_trx('DEPOSIT', v_acct, ROUND(DBMS_RANDOM.VALUE(10, 1000)) * 1000, v_at);
    ELSE
      p_online_trx('WITHDRAW', v_acct, ROUND(DBMS_RANDOM.VALUE(10, 3000)) * 1000, v_at);
    END IF;
  END LOOP;
END;
/
SET FEEDBACK ON
SELECT COUNT(*) trx_count FROM online_trx_log;
