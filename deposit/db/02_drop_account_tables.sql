-- 2편에서 만든 테이블과 시퀀스를 지운다. 실습을 처음부터 다시 할 때만 실행한다.
DROP TABLE account PURGE;
DROP TABLE customer PURGE;
DROP TABLE product PURGE;
DROP SEQUENCE customer_seq;
DROP SEQUENCE account_seq;
