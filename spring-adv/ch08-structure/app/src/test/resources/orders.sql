-- 글의 「실습 준비」 절에서 shop-pg 에 만든 테이블과 데이터
create table orders (id bigint primary key, item text, quantity int);
insert into orders values (1, '키보드', 2);
