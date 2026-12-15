-- 참조 번호 열을 넓힌다. 담보 해지 참조 번호 뒤에 -SURPLUS 를 붙이면 44자라 40자를 넘는다. DEPOSIT 사용자로 실행한다.
ALTER TABLE deposit_tx MODIFY (ref_no VARCHAR2(60));
ALTER TABLE deposit_request MODIFY (ref_no VARCHAR2(60));
