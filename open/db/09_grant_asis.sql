-- TOBE가 ASIS의 테이블을 읽을 수 있게 조회 권한을 부여한다. ASIS로 접속해 실행한다.
GRANT SELECT ON cust_mst TO tobe;
GRANT SELECT ON acct_mst TO tobe;
GRANT SELECT ON trx_hist TO tobe;
