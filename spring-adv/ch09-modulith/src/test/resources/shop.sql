-- 글의 「실습 준비」 절에서 modulith-pg 에 만든 두 테이블과 키보드 재고 5개
create table orders (id bigserial primary key, item text not null, quantity int not null);
create table stock (item text primary key, quantity int not null);
insert into stock values ('키보드', 5);
