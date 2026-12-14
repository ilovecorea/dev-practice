CREATE TABLE flag_test (
  id      NUMBER,
  sms_yn  BOOLEAN DEFAULT FALSE NOT NULL,
  sms_19c CHAR(1) DEFAULT 'N' NOT NULL CONSTRAINT flag_sms_ck CHECK (sms_19c IN ('Y', 'N'))
);
INSERT INTO flag_test (id, sms_yn, sms_19c) VALUES (1, TRUE, 'Y');
INSERT INTO flag_test (id, sms_yn) VALUES (2, 'yes');
INSERT INTO flag_test (id, sms_yn) VALUES (3, 0);
INSERT INTO flag_test (id, sms_19c) VALUES (4, 'y');
SELECT id, sms_yn, sms_19c FROM flag_test ORDER BY id;
SELECT id FROM flag_test WHERE sms_yn;
