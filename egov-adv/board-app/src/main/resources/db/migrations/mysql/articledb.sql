-- ============================================================================
-- mysql 운영 DB 용 DDL — 엔티티 'Article' 마이그레이션
-- ============================================================================
-- 본 파일은 spring.profiles.active 를 hsql 외의 값(mysql) 으로 변경했을 때
-- 적용할 DDL 입니다. 기본 HSQL 프로파일에서는 사용되지 않습니다.
--
-- 적용 방법:
--   - 운영 DB 에 직접 실행하거나 Flyway/Liquibase 등 마이그레이션 도구에 투입.
--   - IDS 테이블은 첫 엔티티 마이그레이션에서 이미 생성되었다고 가정합니다.
--     여기서는 새 엔티티의 채번 row INSERT 만 추가합니다.
-- ============================================================================

CREATE TABLE ARTICLE (
	ARTICLE_ID	VARCHAR(20) NOT NULL PRIMARY KEY,
	BOARD_ID	VARCHAR(20),
	SUBJECT	VARCHAR(100) NOT NULL,
	CONSTRAINT FK_ARTICLE_BOARD_ID FOREIGN KEY (BOARD_ID) REFERENCES BOARD(BOARD_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO IDS VALUES('ARTICLE', 1);
