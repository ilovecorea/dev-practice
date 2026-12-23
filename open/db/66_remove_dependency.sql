-- 운영 대상 객체가 정리 대상 객체를 참조하지 않게 고친다. TOBE로 접속해 실행한다.
-- 1. P_ONLINE_TRX 에서 실습용 장애 구간(SIM_FAULT) 확인을 뺀다.
-- 2. P_DAILY_RECON 의 시작 잔액을 CUTOVER_SNAPSHOT 대신 마감일별 잔액 합계(DAILY_BALANCE)에서 읽는다.
CREATE TABLE daily_balance (
  base_date      DATE    NOT NULL,
  total_balance  NUMBER  NOT NULL,
  CONSTRAINT pk_daily_balance PRIMARY KEY (base_date)
);
-- 오픈 첫날의 시작 잔액은 이관 작업으로 한 번만 옮긴다.
INSERT INTO daily_balance (base_date, total_balance)
SELECT DATE '2026-12-08', val FROM cutover_snapshot WHERE snap_tag = 'DAY-START' AND item = '잔액 합계';
INSERT INTO ops_object VALUES ('DAILY_BALANCE', 'TABLE', '마감일별 잔액 합계', '시스템 운영');
COMMIT;

CREATE OR REPLACE PROCEDURE p_online_trx (
  p_trx_code   IN VARCHAR2,
  p_account_no IN VARCHAR2,
  p_amount     IN NUMBER,
  p_at         IN DATE
) IS
  v_start   TIMESTAMP := SYSTIMESTAMP;
  v_status  account.status%TYPE;
  v_balance account.balance%TYPE;
  v_seq     NUMBER;
  v_code    VARCHAR2(4) := '0000';
BEGIN
  SELECT status, balance INTO v_status, v_balance
    FROM account WHERE account_no = p_account_no FOR UPDATE;
  IF v_status <> 'ACTIVE' THEN
    v_code := 'E102';
  ELSIF p_trx_code = 'WITHDRAW' AND v_balance < p_amount THEN
    v_code := 'E101';
  ELSIF p_trx_code IN ('DEPOSIT', 'WITHDRAW') THEN
    v_balance := v_balance + CASE p_trx_code WHEN 'DEPOSIT' THEN p_amount ELSE -p_amount END;
    UPDATE account SET balance = v_balance WHERE account_no = p_account_no;
    SELECT NVL(MAX(seq), 0) + 1 INTO v_seq
      FROM account_transaction WHERE account_no = p_account_no;
    INSERT INTO account_transaction
           (account_no, seq, transacted_at, type, amount, balance_after, cancelled)
    VALUES (p_account_no, v_seq, p_at, p_trx_code, p_amount, v_balance, 'N');
  END IF;
  INSERT INTO online_trx_log (requested_at, trx_code, account_no, amount, result_code, elapsed_ms)
  VALUES (p_at, p_trx_code, p_account_no, p_amount, v_code,
          EXTRACT(SECOND FROM (SYSTIMESTAMP - v_start)) * 1000);
  COMMIT;
END;
/

CREATE OR REPLACE PROCEDURE p_daily_recon (p_day IN DATE) IS
  v_ol_cnt NUMBER; v_ol_net NUMBER;
  v_th_cnt NUMBER; v_th_net NUMBER;
  v_start  NUMBER; v_now    NUMBER;
  v_acct   NUMBER; v_diff   NUMBER;
  PROCEDURE put (p_no NUMBER, p_item VARCHAR2, p_v1 NUMBER, p_v2 NUMBER, p_ok BOOLEAN) IS
    -- 19c의 SQL 문에는 BOOLEAN 값을 쓸 수 없으므로, 결과를 PL/SQL 변수에 먼저 담는다.
    v_result VARCHAR2(4) := CASE WHEN p_ok THEN 'PASS' ELSE 'FAIL' END;
  BEGIN
    INSERT INTO recon_result (base_date, check_no, check_item, val1, val2, result)
    VALUES (p_day, p_no, p_item, p_v1, p_v2, v_result);
  END;
BEGIN
  DELETE FROM recon_result WHERE base_date = p_day;
  SELECT COUNT(*), NVL(SUM(CASE trx_code WHEN 'DEPOSIT' THEN amount ELSE -amount END), 0)
    INTO v_ol_cnt, v_ol_net
    FROM online_trx_log
   WHERE result_code = '0000' AND trx_code IN ('DEPOSIT', 'WITHDRAW')
     AND requested_at >= p_day AND requested_at < p_day + 1;
  SELECT COUNT(*), NVL(SUM(CASE type WHEN 'DEPOSIT' THEN amount ELSE -amount END), 0)
    INTO v_th_cnt, v_th_net
    FROM account_transaction
   WHERE transacted_at >= p_day AND transacted_at < p_day + 1;
  -- 시작 잔액은 직전 마감일의 잔액 합계를 쓴다.
  SELECT total_balance INTO v_start FROM daily_balance
   WHERE base_date = (SELECT MAX(base_date) FROM daily_balance WHERE base_date < p_day);
  SELECT SUM(balance) INTO v_now FROM account;
  SELECT COUNT(*), COUNT(CASE WHEN a.balance <> l.bal_after THEN 1 END)
    INTO v_acct, v_diff
    FROM (SELECT account_no, MAX(balance_after) KEEP (DENSE_RANK LAST ORDER BY seq) bal_after
            FROM account_transaction
           WHERE transacted_at >= p_day AND transacted_at < p_day + 1
           GROUP BY account_no) l
    JOIN account a ON a.account_no = l.account_no;
  put(1, '입출금 건수',      v_ol_cnt,          v_th_cnt, v_ol_cnt = v_th_cnt);
  put(2, '입출금 순액',      v_ol_net,          v_th_net, v_ol_net = v_th_net);
  put(3, '잔액 합계 증감',   v_now - v_start,   v_th_net, v_now - v_start = v_th_net);
  put(4, '잔액 불일치 계좌', v_acct,            v_diff,   v_diff = 0);
  -- 오늘의 잔액 합계를 다음 마감일의 시작 잔액으로 남긴다.
  MERGE INTO daily_balance d USING (SELECT p_day base_date, v_now total_balance FROM dual) s
     ON (d.base_date = s.base_date)
   WHEN MATCHED THEN UPDATE SET d.total_balance = s.total_balance
   WHEN NOT MATCHED THEN INSERT (base_date, total_balance) VALUES (s.base_date, s.total_balance);
  COMMIT;
END;
/
