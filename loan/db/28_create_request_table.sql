-- 보상 거래(취소)와 요청 기록. DEPOSIT 사용자로 실행한다.
ALTER TABLE deposit_tx DROP CONSTRAINT ck_tx_type;
ALTER TABLE deposit_tx ADD CONSTRAINT ck_tx_type CHECK (tx_type IN ('DEPOSIT', 'WITHDRAW', 'CANCEL'));
ALTER TABLE deposit_tx ADD (cancel_tx_id NUMBER(12));

-- 참조 번호, 요청 종류, 계좌가 같은 요청은 같은 요청으로 본다. 처음 처리한 결과를 기록해 두고 다시 오면 그 결과를 돌려준다.
CREATE TABLE deposit_request (
  ref_no         VARCHAR2(40)  NOT NULL,
  req_type       VARCHAR2(10)  NOT NULL,
  account_no     VARCHAR2(20)  NOT NULL,
  tx_id          NUMBER(12),
  amount         NUMBER(15)    NOT NULL,
  balance_after  NUMBER(15)    NOT NULL,
  pledge_id      NUMBER(12),
  created_at     TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_deposit_request PRIMARY KEY (ref_no, req_type, account_no),
  CONSTRAINT ck_request_type CHECK (req_type IN ('DEPOSIT', 'WITHDRAW', 'CLOSE', 'CANCEL'))
);
