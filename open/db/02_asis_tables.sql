-- 이전 시스템(ASIS)의 테이블. 외래키가 없고, 날짜는 'YYYYMMDD' 문자열, 상태는 숫자 코드다.
CREATE TABLE cmm_cd (
  cd_grp  VARCHAR2(10) NOT NULL,
  cd      VARCHAR2(5)  NOT NULL,
  cd_nm   VARCHAR2(50) NOT NULL,
  CONSTRAINT pk_cmm_cd PRIMARY KEY (cd_grp, cd)
);

CREATE TABLE cust_mst (
  cust_no   CHAR(10)     NOT NULL,
  cust_nm   VARCHAR2(50),
  birth_dt  VARCHAR2(8),
  cust_tp   CHAR(1),
  reg_dt    VARCHAR2(8),
  CONSTRAINT pk_cust_mst PRIMARY KEY (cust_no)
);

CREATE TABLE acct_mst (
  acct_no   VARCHAR2(14) NOT NULL,
  cust_no   CHAR(10),
  prd_cd    CHAR(3),
  acct_st   CHAR(1),
  open_dt   VARCHAR2(8),
  cls_dt    VARCHAR2(8),
  bal       NUMBER(15),
  brch_cd   CHAR(4),
  CONSTRAINT pk_acct_mst PRIMARY KEY (acct_no)
);

CREATE TABLE trx_hist (
  acct_no   VARCHAR2(14) NOT NULL,
  trx_seq   NUMBER(7)    NOT NULL,
  trx_dt    VARCHAR2(8),
  trx_tm    VARCHAR2(6),
  trx_cd    CHAR(2),
  trx_amt   NUMBER(15),
  aft_bal   NUMBER(15),
  cncl_yn   CHAR(1),
  CONSTRAINT pk_trx_hist PRIMARY KEY (acct_no, trx_seq)
);
