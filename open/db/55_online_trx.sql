-- 오픈 뒤 온라인 거래를 흉내 내는 테이블과 프로시저를 만든다. TOBE로 접속해 실행한다.
-- ONLINE_TRX_LOG: 거래마다 요청 시각, 거래 코드, 결과 코드, 처리 시간을 기록한다.
-- SIM_FAULT: 실습에서 장애를 일부러 내는 구간을 적는다.
CREATE TABLE online_trx_log (
  trx_id        NUMBER GENERATED ALWAYS AS IDENTITY,
  requested_at  DATE          NOT NULL,
  trx_code      VARCHAR2(10)  NOT NULL CHECK (trx_code IN ('INQUIRY', 'DEPOSIT', 'WITHDRAW')),
  account_no    VARCHAR2(14)  NOT NULL,
  amount        NUMBER(18),
  result_code   VARCHAR2(4)   NOT NULL,
  elapsed_ms    NUMBER(10, 3) NOT NULL,
  CONSTRAINT pk_online_trx_log PRIMARY KEY (trx_id)
);
CREATE TABLE sim_fault (
  trx_code  VARCHAR2(10)  NOT NULL,
  from_at   DATE          NOT NULL,
  to_at     DATE          NOT NULL
);

-- 결과 코드: 0000 정상, E101 잔액 부족, E102 거래할 수 없는 계좌, E900 시스템 오류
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
  v_fault   NUMBER;
BEGIN
  SELECT COUNT(*) INTO v_fault FROM sim_fault
   WHERE trx_code = p_trx_code AND p_at >= from_at AND p_at < to_at;
  IF v_fault > 0 THEN
    v_code := 'E900';
  ELSE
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
  END IF;
  INSERT INTO online_trx_log (requested_at, trx_code, account_no, amount, result_code, elapsed_ms)
  VALUES (p_at, p_trx_code, p_account_no, p_amount, v_code,
          EXTRACT(SECOND FROM (SYSTIMESTAMP - v_start)) * 1000);
  COMMIT;
END;
/
