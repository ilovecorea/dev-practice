CREATE USER bank_read IDENTIFIED BY "Read_123";
GRANT CREATE SESSION TO bank_read;
GRANT SELECT ON bank.account TO bank_read;
