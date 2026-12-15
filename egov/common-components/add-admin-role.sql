-- 8편: 일반회원관리 화면(/uss/umt/EgovMberManage.do)을 관리자 전용으로 바꾼다.
-- 공통컴포넌트의 MySQL 데이터베이스(com)에 실행한 뒤, 애플리케이션을 다시 시작해야 적용된다.
-- Spring Security 는 시작할 때 읽은 롤 목록을 메모리에 저장해 쓰기 때문이다.
INSERT INTO COMTNROLEINFO (ROLE_CODE, ROLE_NM, ROLE_PTTRN, ROLE_DC, ROLE_TY, ROLE_SORT, ROLE_CREAT_DE)
VALUES ('web-000013', '일반회원관리', '\\A/uss/umt/EgovMberManage\\.do.*\\Z',
        '일반회원관리 화면 관리자 전용', 'url', '0', SYSDATE());
INSERT INTO COMTNAUTHORROLERELATE (AUTHOR_CODE, ROLE_CODE, CREAT_DT)
VALUES ('ROLE_ADMIN', 'web-000013', SYSDATE());
