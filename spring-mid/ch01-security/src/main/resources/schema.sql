-- Spring Security JDBC 인증 문서의 기본 스키마를 PostgreSQL 용으로 고치고, 다시 실행해도 오류가 나지 않게 if not exists 를 붙였다.
create table if not exists users (
    username varchar(50) not null primary key,
    password varchar(500) not null,
    enabled boolean not null
);

create table if not exists authorities (
    username varchar(50) not null references users (username),
    authority varchar(50) not null
);

create unique index if not exists ix_auth_username on authorities (username, authority);
