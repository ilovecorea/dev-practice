-- 레거시 수신 시스템의 테이블. LEGACY로 접속해 실행한다.
CREATE TABLE cmm_cd (
  cd_grp  VARCHAR2(10)  NOT NULL,
  cd      VARCHAR2(10)  NOT NULL,
  cd_nm   VARCHAR2(100) NOT NULL,
  CONSTRAINT pk_cmm_cd PRIMARY KEY (cd_grp, cd)
);

CREATE TABLE acct_mst (
  acct_no    VARCHAR2(14) NOT NULL,
  cust_nm    VARCHAR2(50) NOT NULL,
  prod_cd    CHAR(2)      NOT NULL,
  bal        NUMBER(18)   DEFAULT 0 NOT NULL,
  open_dt    CHAR(8)      NOT NULL,
  mtrt_dt    CHAR(8),
  acct_st    CHAR(1)      DEFAULT '1' NOT NULL,
  last_tx_dt CHAR(8),
  CONSTRAINT pk_acct_mst PRIMARY KEY (acct_no)
);

CREATE TABLE tx_hst (
  acct_no  VARCHAR2(14) NOT NULL,
  tx_seq   NUMBER(10)   NOT NULL,
  tx_dt    CHAR(8)      NOT NULL,
  tx_tm    CHAR(6)      NOT NULL,
  tx_cd    VARCHAR2(6)  NOT NULL,
  tx_amt   NUMBER(18)   NOT NULL,
  aft_bal  NUMBER(18)   NOT NULL,
  tx_key   VARCHAR2(64) NOT NULL,
  reg_dtm  DATE         DEFAULT SYSDATE NOT NULL,
  CONSTRAINT pk_tx_hst PRIMARY KEY (acct_no, tx_seq)
);
