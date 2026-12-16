-- 운영 조직이 넘겨받을 객체 목록(OPS_OBJECT)을 만든다. TOBE로 접속해 실행한다.
-- 운영 매뉴얼의 "운영 대상 객체" 목록과 같은 내용을 테이블로 관리한다.
CREATE TABLE ops_object (
  object_name  VARCHAR2(30)  NOT NULL,
  object_type  VARCHAR2(20)  NOT NULL,
  purpose      VARCHAR2(60)  NOT NULL,
  owner_team   VARCHAR2(20)  NOT NULL,
  CONSTRAINT pk_ops_object PRIMARY KEY (object_name, object_type)
);
INSERT INTO ops_object VALUES ('CUSTOMER',            'TABLE',     '고객',                 '수신 운영');
INSERT INTO ops_object VALUES ('ACCOUNT',             'TABLE',     '계좌와 잔액',          '수신 운영');
INSERT INTO ops_object VALUES ('ACCOUNT_TRANSACTION', 'TABLE',     '거래 내역',            '수신 운영');
INSERT INTO ops_object VALUES ('PRODUCT',             'TABLE',     '상품',                 '수신 운영');
INSERT INTO ops_object VALUES ('INTEREST_RATE',       'TABLE',     '상품별 이율',          '수신 운영');
INSERT INTO ops_object VALUES ('INTEREST_SETTLEMENT', 'TABLE',     '결산이자',             '수신 운영');
INSERT INTO ops_object VALUES ('ONLINE_TRX_LOG',      'TABLE',     '온라인 거래 기록',     '시스템 운영');
INSERT INTO ops_object VALUES ('RECON_RESULT',        'TABLE',     '일 마감 대사 결과',    '시스템 운영');
INSERT INTO ops_object VALUES ('P_ONLINE_TRX',        'PROCEDURE', '온라인 거래 처리',     '수신 운영');
INSERT INTO ops_object VALUES ('P_SETTLE_INTEREST',   'PROCEDURE', '결산이자 처리',        '수신 운영');
INSERT INTO ops_object VALUES ('P_DAILY_RECON',       'PROCEDURE', '일 마감 대사',         '시스템 운영');
INSERT INTO ops_object VALUES ('DAILY_RECON_JOB',     'JOB',       '일 마감 대사 배치',    '시스템 운영');
INSERT INTO ops_object VALUES ('OPS_OBJECT',          'TABLE',     '운영 대상 객체 목록',  '시스템 운영');
COMMIT;
