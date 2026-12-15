-- 9편의 member 테이블과, 10편 "트랜잭션 없는 SQL 실행"에서 더한 member_audit 테이블
create table if not exists member (
	id         bigint generated always as identity primary key,
	name       varchar(50)  not null,
	email      varchar(255) not null unique,
	age        integer      not null,
	created_at timestamp    not null default current_timestamp
);

create table if not exists member_audit (
	id         bigint generated always as identity primary key,
	email      varchar(255) not null,
	action     varchar(20)  not null,
	created_at timestamp    not null default current_timestamp
);
