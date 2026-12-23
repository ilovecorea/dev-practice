-- 일 마감 대사를 프로시저로 만들고, 매일 20시에 실행하는 배치 작업으로 등록한다. TOBE로 접속해 실행한다.
-- 대사 항목은 9편의 59_daily_recon.sql 과 같다. 결과는 RECON_RESULT 에 쌓인다.
CREATE TABLE recon_result (
  base_date   DATE          NOT NULL,
  check_no    NUMBER(2)     NOT NULL,
  check_item  VARCHAR2(40)  NOT NULL,
  val1        NUMBER        NOT NULL,
  val2        NUMBER        NOT NULL,
  result      VARCHAR2(4)   NOT NULL CHECK (result IN ('PASS', 'FAIL')),
  checked_at  DATE          DEFAULT SYSDATE NOT NULL,
  CONSTRAINT pk_recon_result PRIMARY KEY (base_date, check_no)
);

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
  SELECT val INTO v_start FROM cutover_snapshot WHERE snap_tag = 'DAY-START' AND item = '잔액 합계';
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
  COMMIT;
END;
/

BEGIN
  DBMS_SCHEDULER.CREATE_JOB(
    job_name        => 'DAILY_RECON_JOB',
    job_type        => 'PLSQL_BLOCK',
    job_action      => 'BEGIN p_daily_recon(TRUNC(SYSDATE)); END;',
    -- 시간대를 지정하지 않으면 스케줄러의 기본 시간대(19c 실습 컨테이너의 PDB는 Etc/GMT)로 실행된다.
    start_date      => TO_TIMESTAMP_TZ(TO_CHAR(SYSDATE, 'YYYY-MM-DD') || ' 20:00:00 Asia/Seoul',
                                       'YYYY-MM-DD HH24:MI:SS TZR'),
    repeat_interval => 'FREQ=DAILY;BYHOUR=20;BYMINUTE=0;BYSECOND=0',
    enabled         => TRUE,
    comments        => '일 마감 대사. 결과는 RECON_RESULT, 담당은 시스템 운영');
END;
/
