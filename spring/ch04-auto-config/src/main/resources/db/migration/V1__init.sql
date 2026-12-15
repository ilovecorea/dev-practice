-- 4편 "모듈 분리와 스타터": spring-boot-starter-flyway 가 있어야 시작할 때 이 마이그레이션이 실행된다.
create table greeting_log (
	id      bigint primary key,
	message varchar(100) not null
);
