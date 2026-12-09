-- 이자 지급 테이블과 프로시저. 문장은 "/" 만 있는 줄로 나눈다.
CREATE TABLE tx_history (
    tx_id      NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_no VARCHAR2(14) NOT NULL REFERENCES account (account_no),
    tx_type    VARCHAR2(3)  NOT NULL,
    amount     NUMBER(15)   NOT NULL,
    memo       VARCHAR2(50),
    tx_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL
)
/
CREATE OR REPLACE PROCEDURE pay_interest (
    p_account_no IN VARCHAR2,
    p_amount     IN NUMBER,
    p_memo       IN VARCHAR2
) AS
BEGIN
    -- 금액이 없거나 0 이하이면 아무것도 바꾸지 않고 오류를 던진다.
    IF p_amount IS NULL OR p_amount <= 0 THEN
        RAISE_APPLICATION_ERROR(-20001, '이자 금액은 0보다 커야 합니다: ' || p_amount);
    END IF;
    -- 잔액을 올린다. 바뀐 행이 없으면 계좌가 없는 것이다.
    UPDATE account SET balance = balance + p_amount WHERE account_no = p_account_no;
    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(-20002, '계좌가 없습니다: ' || p_account_no);
    END IF;
    -- 이자 거래(INT)를 거래 내역에 남긴다. 커밋은 호출한 쪽에서 한다.
    INSERT INTO tx_history (account_no, tx_type, amount, memo) VALUES (p_account_no, 'INT', p_amount, p_memo);
END;
/
