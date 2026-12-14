-- 11-dependency.sql에서 바꾼 거래 테이블을 처음 상태로 되돌린다.
alter table txn drop (channel);
alter table txn modify (memo varchar2(100 char));
alter package acct_pkg compile body;
