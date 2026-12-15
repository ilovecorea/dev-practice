-- 9편 "테이블 만들기": spring.sql.init.mode=always 라서 시작할 때마다 실행된다.
create table if not exists member (
	id         bigint generated always as identity primary key,
	name       varchar(50)  not null,
	email      varchar(255) not null unique,
	age        integer      not null,
	created_at timestamp    not null default current_timestamp
);
