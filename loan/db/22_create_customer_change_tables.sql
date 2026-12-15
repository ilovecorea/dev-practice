-- 수신과 여신 쪽 고객 번호 변경 이력. 같은 내용을 DEPOSIT 사용자와 LOAN 사용자로 각각 실행한다.
CREATE TABLE customer_no_change (
  merge_id     NUMBER(12)    NOT NULL,
  target_no    VARCHAR2(20)  NOT NULL,
  old_no       VARCHAR2(10)  NOT NULL,
  new_no       VARCHAR2(10)  NOT NULL,
  changed_at   TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
  CONSTRAINT pk_customer_no_change PRIMARY KEY (merge_id, target_no)
);
