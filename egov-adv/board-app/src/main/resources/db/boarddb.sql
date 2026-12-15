CREATE MEMORY TABLE BOARD(
	BOARD_ID VARCHAR(20) NOT NULL PRIMARY KEY,
	TITLE VARCHAR(200) NOT NULL,
	CONTENT LONGVARCHAR,
	WRITER VARCHAR(50),
	CREATED_AT TIMESTAMP
);

CREATE MEMORY TABLE IDS(
	TABLE_NAME VARCHAR(16) NOT NULL PRIMARY KEY,
	NEXT_ID DECIMAL(30) NOT NULL
);

INSERT INTO IDS VALUES('BOARD', 1);

-- ============================================================================
-- 엔티티 'Article' 추가 마이그레이션 SQL  (egov_add_entity 생성)
-- ============================================================================
-- 이 파일은 단독 실행되지 않습니다. egov_add_entity 가 만든 CRUD 코드가 정상
-- 동작하려면 아래 SQL 을 기존 DB 에 적용해야 합니다.
--
-- 적용 방법 (택일):
--   (a) 기존 시드 SQL 파일 (예: src/main/resources/db/{firstEntityLower}db.sql)
--       의 끝에 이 파일 내용을 추가한다.
--   (b) HSQL Database Manager/DBeaver 등에서 별도로 직접 실행한다.
--
-- 적용 후 IDS 테이블에 'ARTICLE' row 가 존재해야
-- egovArticleIdGnrService 빈이 새 ID 를 발급할 수 있습니다.
-- ============================================================================

CREATE MEMORY TABLE ARTICLE(
	ARTICLE_ID VARCHAR(20) NOT NULL PRIMARY KEY,
	BOARD_ID VARCHAR(20),
	SUBJECT VARCHAR(100) NOT NULL,
	CONSTRAINT FK_ARTICLE_BOARD_ID FOREIGN KEY (BOARD_ID) REFERENCES BOARD(BOARD_ID)
);

INSERT INTO IDS VALUES('ARTICLE', 1);
