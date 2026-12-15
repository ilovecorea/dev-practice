DROP TABLE txn_history PURGE;
DROP SEQUENCE txn_seq;
ALTER TABLE account DROP COLUMN last_txn_seq;
