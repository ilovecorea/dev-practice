-- 정보계와 조회 전용 DB 가 원장을 읽을 수 있게 권한을 준다. core 사용자로 실행한다.
-- 실제 은행에서는 서버가 다르므로 DB 링크나 파일로 넘긴다. 실습에서는 한 DB 안의 다른 사용자로 그 관계를 흉내 낸다.
grant select on account to info;
grant select on tx_hist to info;
grant select on biz_day to info;
grant select on account to replica;
grant select on tx_hist to replica;
