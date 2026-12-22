-- 26ai 전용. reservable 열이 있는 실습 테이블을 만든다. 잔액은 0 밑으로 내려갈 수 없다.
create table resv_demo (
  id      number primary key,
  balance number reservable constraint resv_ck check (balance >= 0)
);
insert into resv_demo values (1, 100000);
commit;
select table_name from user_tables where table_name like 'SYS_RESERVJRNL%';
